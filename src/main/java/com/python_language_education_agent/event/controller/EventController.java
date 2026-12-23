package com.python_language_education_agent.event.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.event.entity.AgentRole;
import com.python_language_education_agent.event.entity.vo.RecordEventVo;
import com.python_language_education_agent.event.entity.Eventlog;
import com.python_language_education_agent.event.service.EventService;
import com.python_language_education_agent.session.service.LearningSessionService;
import com.python_language_education_agent.session.entity.LearningSession;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 事件控制器：统一事件记录/回放/看板统计
 */
@RestController
@RequestMapping("/api/events")
@Slf4j
public class EventController {

    private final EventService service;
    private final LearningSessionService sessionService;

    public EventController(EventService service, LearningSessionService sessionService) {
        this.service = service;
        this.sessionService = sessionService;
    }

    /**
     * 记录事件
     */
    @PostMapping
    public Result<Map<String, Object>> recordEvent(@RequestBody RecordEventVo vo) {
        log.info("EventController.recordEvent 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();

        // agentRole 可选：字符串名称或数字
        AgentRole agentRole = null;
        Object roleObj = vo.getAgentRole();
        if (roleObj != null) {
            if (roleObj instanceof Number) {
                agentRole = AgentRole.fromCode(((Number) roleObj).intValue());
            } else {
                try {
                    agentRole = AgentRole.valueOf(roleObj.toString());
                } catch (IllegalArgumentException e) {
                    log.error("EventController.recordEvent 执行出错: " + e.getMessage(), e);
                    throw new BusinessException("未知环节标识: " + roleObj);
                }
            }
        }

        // 会话由后端自动定位，前端无需传 sessionId
        LearningSession active = sessionService.resolveActiveSession(userId);
        Integer eventId = service.record(active.getSessionId(), userId, vo.getEventType(), agentRole, vo.getPayload(), vo.getDescription());

        Map<String, Object> data = new HashMap<>();
        data.put("eventId", eventId);
        result = Result.success("事件记录成功", data);
        log.info("EventController.recordEvent 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 事件详情
     */
    @GetMapping("/{eventId}")
    public Result<Map<String, Object>> getEvent(@PathVariable Integer eventId) {
        log.info("EventController.getEvent 事件流: 进入, eventId=" + eventId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Eventlog event = service.getEvent(eventId);
        result = Result.success(toMap(event));
        log.info("EventController.getEvent 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 事件回放：回放当前用户活跃会话的完整学习过程（后端自动定位，无需前端传 sessionId）
     */
    @GetMapping("/replay/current")
    public Result<List<Map<String, Object>>> replayCurrent() {
        log.info("EventController.replayCurrent 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = sessionService.resolveActiveSession(userId);
        List<Eventlog> events = service.replay(active.getSessionId());
        result = Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("EventController.replayCurrent 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 当前用户的事件列表（/me，避免与 /{eventId} 路由冲突）
     */
    @GetMapping("/me")
    public Result<List<Map<String, Object>>> getUserEvents() {
        log.info("EventController.getUserEvents 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        List<Eventlog> events = service.getUserEvents(userId);
        result = Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("EventController.getUserEvents 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按事件类型查询
     */
    @GetMapping("/type/{eventType}")
    public Result<List<Map<String, Object>>> getEventsByType(@PathVariable String eventType) {
        log.info("EventController.getEventsByType 事件流: 进入, eventType=" + eventType);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<Eventlog> events = service.getEventsByType(eventType);
        result = Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("EventController.getEventsByType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 看板统计：当前用户活跃会话的各事件类型数量（后端自动定位，无需前端传 sessionId）
     */
    @GetMapping("/stats/current")
    public Result<Map<String, Object>> currentSessionStats() {
        log.info("EventController.currentSessionStats 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = sessionService.resolveActiveSession(userId);
        result = Result.success(service.sessionStats(active.getSessionId()));
        log.info("EventController.currentSessionStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 当前用户事件统计
     */
    @GetMapping("/stats/me")
    public Result<Map<String, Object>> userStats() {
        log.info("EventController.userStats 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        result = Result.success(service.userStats(userId));
        log.info("EventController.userStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 最近事件：当前用户活跃会话的最近事件（后端自动定位，无需前端传 sessionId）
     */
    @GetMapping("/recent/current")
    public Result<List<Map<String, Object>>> recentCurrentEvents(@RequestParam(defaultValue = "10") int limit) {
        log.info("EventController.recentCurrentEvents 事件流: 进入, limit=" + limit);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = sessionService.resolveActiveSession(userId);
        List<Eventlog> events = service.getRecentEvents(active.getSessionId(), limit);
        result = Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("EventController.recentCurrentEvents 事件流: 返回, 结果: " + result);
        return result;
    }

    private Integer getCurrentUserId() {
        log.info("EventController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("EventController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    private Map<String, Object> toMap(Eventlog event) {
        log.info("EventController.toMap 事件流: 进入, event=" + event);
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new HashMap<>();
        map.put("eventId", event.getEventId());
        map.put("sessionId", event.getSessionId());
        map.put("userId", event.getUserId());
        map.put("eventType", event.getEventType());
        map.put("agentRole", event.getAgentRole());
        map.put("payload", event.getPayload());
        map.put("eventDescription", event.getEventDescription());
        map.put("eventTime", event.getEventTime());
        result = map;
        log.info("EventController.toMap 事件流: 返回, 结果: " + result);
        return result;
    }
}