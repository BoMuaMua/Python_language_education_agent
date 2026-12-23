package com.python_language_education_agent.course.controller;

import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.course.entity.vo.WeekSubmitVo;
import com.python_language_education_agent.course.service.WeekPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 八周课程周计划接口（E-01 周编排 + 子任务提交入口校验，登录即可）
 */
@RestController
@RequestMapping("/api/weeks")
@Slf4j
public class WeekPlanController {

    private final WeekPlanService weekPlanService;

    public WeekPlanController(WeekPlanService weekPlanService) {
        this.weekPlanService = weekPlanService;
    }

    /**
     * GET /api/weeks — 获取8周概要列表（登录即可）
     */
    @GetMapping
    public Result<List<Map<String, Object>>> listWeeks() {
        log.info("WeekPlanController.listWeeks 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success(weekPlanService.getWeekPlans());
        log.info("WeekPlanController.listWeeks 事件流: 返回, 结果条数: " + (result.getData() == null ? 0 : result.getData().size()));
        return result;
    }

    /**
     * GET /api/weeks/{weekNo} — 获取某周详情（含子任务提交状态）
     */
    @GetMapping("/{weekNo}")
    public Result<Map<String, Object>> getWeekDetail(@PathVariable Integer weekNo) {
        log.info("WeekPlanController.getWeekDetail 事件流: 进入, weekNo=" + weekNo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success(weekPlanService.getWeekDetail(weekNo));
        log.info("WeekPlanController.getWeekDetail 事件流: 返回, weekNo=" + weekNo);
        return result;
    }

    /**
     * POST /api/weeks/{weekNo}/submit — 提交子任务（入口校验）
     */
    @PostMapping("/{weekNo}/submit")
    public Result<Map<String, Object>> submitSubtask(@PathVariable Integer weekNo, @RequestBody WeekSubmitVo vo) {
        log.info("WeekPlanController.submitSubtask 事件流: 进入, weekNo=" + weekNo + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        result = weekPlanService.submitSubtask(userId, weekNo, vo.getSubtaskId(), vo.getContent());
        log.info("WeekPlanController.submitSubtask 事件流: 返回, weekNo=" + weekNo + ", code=" + result.getCode());
        return result;
    }

    /**
     * POST /api/weeks/{weekNo}/template — 一键生成该周提交模板
     */
    @PostMapping("/{weekNo}/template")
    public Result<Map<String, Object>> generateTemplate(@PathVariable Integer weekNo) {
        log.info("WeekPlanController.generateTemplate 事件流: 进入, weekNo=" + weekNo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success(weekPlanService.generateTemplate(weekNo));
        log.info("WeekPlanController.generateTemplate 事件流: 返回, weekNo=" + weekNo);
        return result;
    }

    /**
     * 获取当前登录用户ID, 未登录抛 401
     */
    private Integer getCurrentUserId() {
        log.info("WeekPlanController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            log.warn("WeekPlanController.getCurrentUserId 事件流: 未认证");
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("WeekPlanController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
