package com.python_language_education_agent.controller;

import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.AgentRole;
import com.python_language_education_agent.entity.Eventlog;
import com.python_language_education_agent.service.EventService;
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
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    /**
     * 记录事件
     */
    @PostMapping
    public Result<Map<String, Object>> recordEvent(@RequestBody Map<String, Object> request) {
        Integer userId = getCurrentUserId();
        String sessionId = (String) request.get("sessionId");
        String eventType = (String) request.get("eventType");
        String payload = (String) request.get("payload");
        String description = (String) request.get("description");

        // agentRole 可选：字符串名称或数字
        AgentRole agentRole = null;
        Object roleObj = request.get("agentRole");
        if (roleObj != null) {
            if (roleObj instanceof Number) {
                agentRole = AgentRole.fromCode(((Number) roleObj).intValue());
            } else {
                try {
                    agentRole = AgentRole.valueOf(roleObj.toString());
                } catch (IllegalArgumentException e) {
                    throw new BusinessException("未知环节标识: " + roleObj);
                }
            }
        }

        Integer eventId = service.record(sessionId, userId, eventType, agentRole, payload, description);

        Map<String, Object> data = new HashMap<>();
        data.put("eventId", eventId);
        return Result.success("事件记录成功", data);
    }

    /**
     * 事件详情
     */
    @GetMapping("/{eventId}")
    public Result<Map<String, Object>> getEvent(@PathVariable Integer eventId) {
        Eventlog event = service.getEvent(eventId);
        return Result.success(toMap(event));
    }

    /**
     * 事件回放：按会话号回放完整学习过程
     */
    @GetMapping("/replay/{sessionId}")
    public Result<List<Map<String, Object>>> replay(@PathVariable String sessionId) {
        List<Eventlog> events = service.replay(sessionId);
        return Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 当前用户的事件列表
     */
    @GetMapping
    public Result<List<Map<String, Object>>> getUserEvents() {
        Integer userId = getCurrentUserId();
        List<Eventlog> events = service.getUserEvents(userId);
        return Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 按事件类型查询
     */
    @GetMapping("/type/{eventType}")
    public Result<List<Map<String, Object>>> getEventsByType(@PathVariable String eventType) {
        List<Eventlog> events = service.getEventsByType(eventType);
        return Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 看板统计：按会话聚合各事件类型数量
     */
    @GetMapping("/stats/{sessionId}")
    public Result<Map<String, Object>> sessionStats(@PathVariable String sessionId) {
        return Result.success(service.sessionStats(sessionId));
    }

    /**
     * 当前用户事件统计
     */
    @GetMapping("/stats/me")
    public Result<Map<String, Object>> userStats() {
        Integer userId = getCurrentUserId();
        return Result.success(service.userStats(userId));
    }

    /**
     * 最近事件
     */
    @GetMapping("/recent/{sessionId}")
    public Result<List<Map<String, Object>>> recentEvents(@PathVariable String sessionId,
                                                          @RequestParam(defaultValue = "10") int limit) {
        List<Eventlog> events = service.getRecentEvents(sessionId, limit);
        return Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
    }

    private Integer getCurrentUserId() {
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        return user.getUserId();
    }

    private Map<String, Object> toMap(Eventlog event) {
        Map<String, Object> map = new HashMap<>();
        map.put("eventId", event.getEventId());
        map.put("sessionId", event.getSessionId());
        map.put("userId", event.getUserId());
        map.put("eventType", event.getEventType());
        map.put("agentRole", event.getAgentRole());
        map.put("payload", event.getPayload());
        map.put("eventDescription", event.getEventDescription());
        map.put("eventTime", event.getEventTime());
        return map;
    }
}
