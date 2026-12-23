package com.python_language_education_agent.event.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.event.entity.vo.EnqueueVo;
import com.python_language_education_agent.event.service.DualQueueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 请求队列控制器
 */
@RestController
@RequestMapping("/api/queue")
@Slf4j
public class QueueController {

    private final DualQueueService dualQueueService;

    public QueueController(DualQueueService dualQueueService) {
        this.dualQueueService = dualQueueService;
    }

    /**
     * POST /api/queue/enqueue — 入队请求
     * queueType 由后端根据用户 role 决定（学生=student，教师/管理员=teacher）
     */
    @PostMapping("/enqueue")
    public Result<Map<String, Object>> enqueue(@RequestBody EnqueueVo vo) {
        log.info("QueueController.enqueue 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量

        Integer userId = getCurrentUserId();
        Integer role = getCurrentUserRole();

        // 根据角色决定队列类型
        String queueType = determineQueueType(role);

        String requestId = dualQueueService.enqueue(queueType, userId, vo.getRequestType(), vo.getPayload());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("requestId", requestId);
        data.put("deduplicated", false);
        data.put("queueType", queueType);

        result = Result.success("入队成功", data);
        log.info("QueueController.enqueue 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/queue/stats — 队列统计（教师/管理员权限）
     */
    @GetMapping("/stats")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> getStats() {
        log.info("QueueController.getStats 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量

        Map<String, Object> stats = dualQueueService.getQueueStats();
        result = Result.success(stats);

        log.info("QueueController.getStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/queue/recent — 最近请求日志
     */
    @GetMapping("/recent")
    public Result<List<Map<String, Object>>> getRecent(@RequestParam(defaultValue = "20") int limit) {
        log.info("QueueController.getRecent 事件流: 进入, limit=" + limit);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量

        List<Map<String, Object>> recent = dualQueueService.getRecentRequests(limit);
        result = Result.success(recent);

        log.info("QueueController.getRecent 事件流: 返回, 结果: 共 " + recent.size() + " 条");
        return result;
    }

    /**
     * 获取当前登录用户 ID
     */
    private Integer getCurrentUserId() {
        log.info("QueueController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("QueueController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前登录用户角色
     */
    private Integer getCurrentUserRole() {
        log.info("QueueController.getCurrentUserRole 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        result = user.getRole();
        log.info("QueueController.getCurrentUserRole 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 根据角色决定队列类型
     * 1=学生, 2=教师, 3=超级管理员
     */
    private String determineQueueType(Integer role) {
        log.info("QueueController.determineQueueType 事件流: 进入, role=" + role);
        String result; // 事件流日志临时变量
        if (role != null && (role == 2 || role == 3)) {
            result = "teacher";
        } else {
            result = "student";
        }
        log.info("QueueController.determineQueueType 事件流: 返回, 结果: " + result);
        return result;
    }
}
