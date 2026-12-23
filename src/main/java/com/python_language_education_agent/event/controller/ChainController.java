package com.python_language_education_agent.event.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.event.entity.vo.ChainStartVo;
import com.python_language_education_agent.event.entity.vo.ChainStepVo;
import com.python_language_education_agent.event.service.LearningChainService;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.service.LearningSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 主链路编排接口（五角色串联）：
 * 启动链路 / 记录步骤 / 按链路回放 / 链路一致性校验 / 教师端流程记录
 */
@RestController
@RequestMapping("/api/chain")
@Slf4j
public class ChainController {

    private final LearningChainService chainService;
    private final LearningSessionService sessionService;

    public ChainController(LearningChainService chainService, LearningSessionService sessionService) {
        this.chainService = chainService;
        this.sessionService = sessionService;
    }

    /**
     * POST /api/chain/start — 启动链路
     * 后端自动 resolveActiveSession 取 sessionId, 写 PLAN 事件, 返回 {recordId, sessionId}
     */
    @PostMapping("/start")
    public Result<Map<String, Object>> startChain(@RequestBody ChainStartVo vo) {
        log.info("ChainController.startChain 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = sessionService.resolveActiveSession(userId);

        Integer recordId = chainService.startChain(active.getSessionId(), userId, vo.getTaskDescription());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("recordId", recordId);
        data.put("sessionId", active.getSessionId());
        result = Result.success("链路启动成功", data);
        log.info("ChainController.startChain 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/chain/step — 记录链路步骤
     * 调 recordStep, 返回 {eventId, recordId}
     */
    @PostMapping("/step")
    public Result<Map<String, Object>> recordStep(@RequestBody ChainStepVo vo) {
        log.info("ChainController.recordStep 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = sessionService.resolveActiveSession(userId);

        Integer eventId = chainService.recordStep(active.getSessionId(), userId, vo.getRecordId(), vo.getStepType(), vo.getPayload(), vo.getDescription());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("eventId", eventId);
        data.put("recordId", vo.getRecordId());
        result = Result.success("步骤记录成功", data);
        log.info("ChainController.recordStep 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/chain/replay/{recordId} — 按链路回放
     */
    @GetMapping("/replay/{recordId}")
    public Result<List<Map<String, Object>>> replay(@PathVariable Integer recordId) {
        log.info("ChainController.replay 事件流: 进入, recordId=" + recordId);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        getCurrentUserId(); // 需登录
        result = Result.success(chainService.replayByRecordId(recordId));
        log.info("ChainController.replay 事件流: 返回, 结果: 共 " + (result.getData() == null ? 0 : result.getData().size()) + " 步");
        return result;
    }

    /**
     * GET /api/chain/verify/{recordId} — 链路一致性校验
     */
    @GetMapping("/verify/{recordId}")
    public Result<Map<String, Object>> verify(@PathVariable Integer recordId) {
        log.info("ChainController.verify 事件流: 进入, recordId=" + recordId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 需登录
        result = Result.success(chainService.verifyChainConsistency(recordId));
        log.info("ChainController.verify 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/chain/teacher/records — 教师端流程记录(@RequireRole({2,3}) 教师/超管)
     * 返回所有链路的概要列表
     */
    @GetMapping("/teacher/records")
    @RequireRole({2, 3})
    public Result<List<Map<String, Object>>> teacherRecords() {
        log.info("ChainController.teacherRecords 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        getCurrentUserId(); // 需登录
        result = Result.success(chainService.listChainRecords());
        log.info("ChainController.teacherRecords 事件流: 返回, 结果: 共 " + (result.getData() == null ? 0 : result.getData().size()) + " 条链路");
        return result;
    }

    /**
     * 获取当前登录用户 ID, 未登录抛 401
     */
    private Integer getCurrentUserId() {
        log.info("ChainController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("ChainController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
