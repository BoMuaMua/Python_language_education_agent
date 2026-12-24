package com.python_language_education_agent.session.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.entity.vo.CreateSessionVo;
import com.python_language_education_agent.session.entity.vo.UpdateSessionVo;
import com.python_language_education_agent.session.entity.vo.UpdateLevelVo;
import com.python_language_education_agent.session.service.LearningSessionService;
import com.python_language_education_agent.session.service.UnitProgressService;
import com.python_language_education_agent.session.service.DisclosureService;
import com.python_language_education_agent.session.entity.vo.DisclosureVo;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学习会话控制器
 */
@RestController
@RequestMapping("/api/sessions")
@Slf4j
public class LearningSessionController {

    private final LearningSessionService service;
    private final UnitProgressService unitProgressService;
    private final DisclosureService disclosureService;

    public LearningSessionController(LearningSessionService service, UnitProgressService unitProgressService, DisclosureService disclosureService) {
        this.service = service;
        this.unitProgressService = unitProgressService;
        this.disclosureService = disclosureService;
    }

    /**
     * FR-B-01：获取当前用户活跃会话的单元解锁与进度全览
     */
    @GetMapping("/units")
    public Result<List<Map<String, Object>>> getUnitOverview() {
        log.info("LearningSessionController.getUnitOverview 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        List<Map<String, Object>> overview = unitProgressService.getUnitOverview(active.getSessionId(), userId);
        result = Result.success(overview);
        log.info("LearningSessionController.getUnitOverview 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * FR-B-02：生成指定单元在指定披露层级的内容（L1-L4 渐进披露）
     */
    @PostMapping("/disclosure")
    public Result<Map<String, Object>> getDisclosure(@RequestBody DisclosureVo vo) {
        log.info("LearningSessionController.getDisclosure 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        Map<String, Object> disclosure = disclosureService.generateDisclosure(vo.getUnitId(), vo.getLevel(), active.getSessionId(), userId);
        // 记录提示消耗（kHintBudget 追踪）
        if (!Boolean.TRUE.equals(disclosure.get("budgetExceeded"))) {
            disclosureService.consumeHint(active.getSessionId(), userId, vo.getUnitId(), vo.getLevel());
        }
        result = Result.success(disclosure);
        log.info("LearningSessionController.getDisclosure 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建会话
     */
    @PostMapping
    public Result<Map<String, Object>> createSession(@RequestBody CreateSessionVo vo) {
        log.info("LearningSessionController.createSession 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();

        LearningSession session = service.createSession(userId, vo.getCourseId());
        result = Result.success("会话创建成功", toMap(session));
        log.info("LearningSessionController.createSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前用户的活跃会话详情（后端自动定位，无需前端传 sessionId）
     */
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentSession() {
        log.info("LearningSessionController.getCurrentSession 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession session = service.resolveActiveSession(userId);
        result = Result.success(toMap(session));
        log.info("LearningSessionController.getCurrentSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前用户的所有会话
     */
    @GetMapping
    public Result<List<Map<String, Object>>> getUserSessions() {
        log.info("LearningSessionController.getUserSessions 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        List<LearningSession> sessions = service.getUserSessions(userId);
        result = Result.success(sessions.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("LearningSessionController.getUserSessions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前用户进行中的会话
     */
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> getActiveSessions() {
        log.info("LearningSessionController.getActiveSessions 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        List<LearningSession> sessions = service.getUserActiveSessions(userId);
        result = Result.success(sessions.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("LearningSessionController.getActiveSessions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新当前用户的活跃会话（后端自动定位，无需前端传 sessionId）
     */
    @PutMapping("/current")
    public Result<Map<String, Object>> updateCurrentSession(@RequestBody UpdateSessionVo vo) {
        log.info("LearningSessionController.updateCurrentSession 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);

        LearningSession session = new LearningSession();
        session.setSessionId(active.getSessionId());
        session.setCourseId(vo.getCourseId());
        session.setCurrentLevel(vo.getCurrentLevel());

        LearningSession updated = service.updateSession(session);
        result = Result.success("会话更新成功", toMap(updated));
        log.info("LearningSessionController.updateCurrentSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 结束当前用户的活跃会话（后端自动定位，无需前端传 sessionId）
     */
    @PostMapping("/current/end")
    public Result<Void> endCurrentSession() {
        log.info("LearningSessionController.endCurrentSession 事件流: 进入");
        Result<Void> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        service.endSession(active.getSessionId());
        result = Result.success("会话已结束", null);
        log.info("LearningSessionController.endCurrentSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录当前用户活跃会话的失败（后端自动定位，无需前端传 sessionId）
     */
    @PostMapping("/current/fail")
    public Result<Map<String, Object>> recordCurrentFail() {
        log.info("LearningSessionController.recordCurrentFail 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        LearningSession session = service.recordFail(active.getSessionId());
        result = Result.success("失败已记录", toMap(session));
        log.info("LearningSessionController.recordCurrentFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 重置当前用户活跃会话的失败计数（后端自动定位，无需前端传 sessionId）
     */
    @PostMapping("/current/reset-fail")
    public Result<Map<String, Object>> resetCurrentFail() {
        log.info("LearningSessionController.resetCurrentFail 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        LearningSession session = service.resetFail(active.getSessionId());
        result = Result.success("失败计数已重置", toMap(session));
        log.info("LearningSessionController.resetCurrentFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录当前用户活跃会话的求助（后端自动定位，无需前端传 sessionId）
     */
    @PostMapping("/current/help")
    public Result<Map<String, Object>> recordCurrentHelp() {
        log.info("LearningSessionController.recordCurrentHelp 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        LearningSession session = service.recordHelp(active.getSessionId());
        result = Result.success("求助已记录", toMap(session));
        log.info("LearningSessionController.recordCurrentHelp 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录当前用户活跃会话的失败（前端约定路径 /api/sessions/fail，后端自动定位活跃会话）
     */
    @PostMapping("/fail")
    public Result<Map<String, Object>> recordFail() {
        log.info("LearningSessionController.recordFail 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        LearningSession session = service.recordFail(active.getSessionId());
        result = Result.success("失败已记录", toMap(session));
        log.info("LearningSessionController.recordFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 重置当前用户活跃会话的失败计数（前端约定路径 /api/sessions/reset-fail，后端自动定位活跃会话）
     */
    @PostMapping("/reset-fail")
    public Result<Map<String, Object>> resetFail() {
        log.info("LearningSessionController.resetFail 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        LearningSession session = service.resetFail(active.getSessionId());
        result = Result.success("失败计数已重置", toMap(session));
        log.info("LearningSessionController.resetFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录当前用户活跃会话的求助（前端约定路径 /api/sessions/help，后端自动定位活跃会话）
     */
    @PostMapping("/help")
    public Result<Map<String, Object>> recordHelp() {
        log.info("LearningSessionController.recordHelp 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = service.resolveActiveSession(userId);
        LearningSession session = service.recordHelp(active.getSessionId());
        result = Result.success("求助已记录", toMap(session));
        log.info("LearningSessionController.recordHelp 事件流: 返回, 结果: " + result);
        return result;
    }

    // FR-B-02：手动 updateLevel 接口已删除。披露层级由系统自动管理：
    // recordFail 每失败2次升1级、recordHelp 每求助1次升1级（封顶L4不跳级）、resetFail 判题通过回落L1。

    /**
     * 获取当前用户 ID（从上下文）
     */
    private Integer getCurrentUserId() {
        log.info("LearningSessionController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("LearningSessionController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 转换为 Map
     */
    private Map<String, Object> toMap(LearningSession session) {
        log.info("LearningSessionController.toMap 事件流: 进入, session=" + session);
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new HashMap<>();
        map.put("sessionId", session.getSessionId());
        map.put("userId", session.getUserId());
        map.put("courseId", session.getCourseId());
        map.put("currentLevel", session.getCurrentLevel());
        map.put("failCount", session.getFailCount());
        map.put("helpCount", session.getHelpCount());
        map.put("status", session.getStatus());
        map.put("startTime", session.getStartTime());
        map.put("lastActiveTime", session.getLastActiveTime());
        result = map;
        log.info("LearningSessionController.toMap 事件流: 返回, 结果: " + result);
        return result;
    }
}