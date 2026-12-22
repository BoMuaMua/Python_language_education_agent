package com.python_language_education_agent.session.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.entity.vo.CreateSessionVo;
import com.python_language_education_agent.session.entity.vo.UpdateSessionVo;
import com.python_language_education_agent.session.entity.vo.UpdateLevelVo;
import com.python_language_education_agent.session.service.LearningSessionService;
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

    public LearningSessionController(LearningSessionService service) {
        this.service = service;
    }

    /**
     * 创建会话
     */
    @PostMapping
    public Result<Map<String, Object>> createSession(@RequestBody CreateSessionVo vo) {
        log.info("LearningSessionController.createSession 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();

        LearningSession session = service.createSession(userId, vo.getCourseId(), vo.getChapId());
        result = Result.success("会话创建成功", toMap(session));
        log.info("LearningSessionController.createSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/{sessionId}")
    public Result<Map<String, Object>> getSession(@PathVariable String sessionId) {
        log.info("LearningSessionController.getSession 事件流: 进入, sessionId=" + sessionId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        LearningSession session = service.getSession(sessionId);
        result = Result.success(toMap(session));
        log.info("LearningSessionController.getSession 事件流: 返回, 结果: " + result);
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
     * 更新会话
     */
    @PutMapping("/{sessionId}")
    public Result<Map<String, Object>> updateSession(@PathVariable String sessionId, @RequestBody UpdateSessionVo vo) {
        log.info("LearningSessionController.updateSession 事件流: 进入, sessionId=" + sessionId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        LearningSession session = new LearningSession();
        session.setSessionId(sessionId);
        session.setCourseId(vo.getCourseId());
        session.setChapId(vo.getChapId());
        session.setCurrentLevel(vo.getCurrentLevel());

        LearningSession updated = service.updateSession(session);
        result = Result.success("会话更新成功", toMap(updated));
        log.info("LearningSessionController.updateSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 结束会话
     */
    @PostMapping("/{sessionId}/end")
    public Result<Void> endSession(@PathVariable String sessionId) {
        log.info("LearningSessionController.endSession 事件流: 进入, sessionId=" + sessionId);
        Result<Void> result; // 事件流日志临时变量
        service.endSession(sessionId);
        result = Result.success("会话已结束", null);
        log.info("LearningSessionController.endSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录失败
     */
    @PostMapping("/{sessionId}/fail")
    public Result<Map<String, Object>> recordFail(@PathVariable String sessionId) {
        log.info("LearningSessionController.recordFail 事件流: 进入, sessionId=" + sessionId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        LearningSession session = service.recordFail(sessionId);
        result = Result.success("失败已记录", toMap(session));
        log.info("LearningSessionController.recordFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 重置失败计数
     */
    @PostMapping("/{sessionId}/reset-fail")
    public Result<Map<String, Object>> resetFail(@PathVariable String sessionId) {
        log.info("LearningSessionController.resetFail 事件流: 进入, sessionId=" + sessionId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        LearningSession session = service.resetFail(sessionId);
        result = Result.success("失败计数已重置", toMap(session));
        log.info("LearningSessionController.resetFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录求助
     */
    @PostMapping("/{sessionId}/help")
    public Result<Map<String, Object>> recordHelp(@PathVariable String sessionId) {
        log.info("LearningSessionController.recordHelp 事件流: 进入, sessionId=" + sessionId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        LearningSession session = service.recordHelp(sessionId);
        result = Result.success("求助已记录", toMap(session));
        log.info("LearningSessionController.recordHelp 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新披露等级
     */
    @PutMapping("/{sessionId}/level")
    public Result<Map<String, Object>> updateLevel(@PathVariable String sessionId, @RequestBody UpdateLevelVo vo) {
        log.info("LearningSessionController.updateLevel 事件流: 进入, sessionId=" + sessionId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        LearningSession session = service.updateLevel(sessionId, vo.getLevel());
        result = Result.success("披露等级已更新", toMap(session));
        log.info("LearningSessionController.updateLevel 事件流: 返回, 结果: " + result);
        return result;
    }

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
        map.put("chapId", session.getChapId());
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