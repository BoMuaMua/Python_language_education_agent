package com.python_language_education_agent.controller;

import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.LearningSession;
import com.python_language_education_agent.service.LearningSessionService;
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
public class LearningSessionController {

    private final LearningSessionService service;

    public LearningSessionController(LearningSessionService service) {
        this.service = service;
    }

    /**
     * 创建会话
     */
    @PostMapping
    public Result<Map<String, Object>> createSession(@RequestBody Map<String, Object> request) {
        Integer userId = getCurrentUserId();
        Integer courseId = request.get("courseId") != null ? Integer.valueOf(request.get("courseId").toString()) : null;
        Integer chapId = request.get("chapId") != null ? Integer.valueOf(request.get("chapId").toString()) : null;

        LearningSession session = service.createSession(userId, courseId, chapId);
        return Result.success("会话创建成功", toMap(session));
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/{sessionId}")
    public Result<Map<String, Object>> getSession(@PathVariable String sessionId) {
        LearningSession session = service.getSession(sessionId);
        return Result.success(toMap(session));
    }

    /**
     * 获取当前用户的所有会话
     */
    @GetMapping
    public Result<List<Map<String, Object>>> getUserSessions() {
        Integer userId = getCurrentUserId();
        List<LearningSession> sessions = service.getUserSessions(userId);
        return Result.success(sessions.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 获取当前用户进行中的会话
     */
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> getActiveSessions() {
        Integer userId = getCurrentUserId();
        List<LearningSession> sessions = service.getUserActiveSessions(userId);
        return Result.success(sessions.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 更新会话
     */
    @PutMapping("/{sessionId}")
    public Result<Map<String, Object>> updateSession(@PathVariable String sessionId, @RequestBody Map<String, Object> request) {
        LearningSession session = new LearningSession();
        session.setSessionId(sessionId);
        if (request.get("courseId") != null) session.setCourseId(Integer.valueOf(request.get("courseId").toString()));
        if (request.get("chapId") != null) session.setChapId(Integer.valueOf(request.get("chapId").toString()));
        if (request.get("currentLevel") != null) session.setCurrentLevel(Integer.valueOf(request.get("currentLevel").toString()));

        LearningSession updated = service.updateSession(session);
        return Result.success("会话更新成功", toMap(updated));
    }

    /**
     * 结束会话
     */
    @PostMapping("/{sessionId}/end")
    public Result<Void> endSession(@PathVariable String sessionId) {
        service.endSession(sessionId);
        return Result.success("会话已结束", null);
    }

    /**
     * 记录失败
     */
    @PostMapping("/{sessionId}/fail")
    public Result<Map<String, Object>> recordFail(@PathVariable String sessionId) {
        LearningSession session = service.recordFail(sessionId);
        return Result.success("失败已记录", toMap(session));
    }

    /**
     * 重置失败计数
     */
    @PostMapping("/{sessionId}/reset-fail")
    public Result<Map<String, Object>> resetFail(@PathVariable String sessionId) {
        LearningSession session = service.resetFail(sessionId);
        return Result.success("失败计数已重置", toMap(session));
    }

    /**
     * 记录求助
     */
    @PostMapping("/{sessionId}/help")
    public Result<Map<String, Object>> recordHelp(@PathVariable String sessionId) {
        LearningSession session = service.recordHelp(sessionId);
        return Result.success("求助已记录", toMap(session));
    }

    /**
     * 更新披露等级
     */
    @PutMapping("/{sessionId}/level")
    public Result<Map<String, Object>> updateLevel(@PathVariable String sessionId, @RequestBody Map<String, Object> request) {
        Integer level = request.get("level") != null ? Integer.valueOf(request.get("level").toString()) : null;
        LearningSession session = service.updateLevel(sessionId, level);
        return Result.success("披露等级已更新", toMap(session));
    }

    /**
     * 获取当前用户 ID（从上下文）
     */
    private Integer getCurrentUserId() {
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        return user.getUserId();
    }

    /**
     * 转换为 Map
     */
    private Map<String, Object> toMap(LearningSession session) {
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
        return map;
    }
}
