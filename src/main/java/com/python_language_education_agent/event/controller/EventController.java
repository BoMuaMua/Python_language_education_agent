package com.python_language_education_agent.event.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.event.entity.AgentRole;
import com.python_language_education_agent.event.entity.vo.RecordEventVo;
import com.python_language_education_agent.event.entity.Eventlog;
import com.python_language_education_agent.event.service.EventService;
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

    public EventController(EventService service) {
        this.service = service;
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

        Integer eventId = service.record(vo.getSessionId(), userId, vo.getEventType(), agentRole, vo.getPayload(), vo.getDescription());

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
     * 事件回放：按会话号回放完整学习过程
     */
    @GetMapping("/replay/{sessionId}")
    public Result<List<Map<String, Object>>> replay(@PathVariable String sessionId) {
        log.info("EventController.replay 事件流: 进入, sessionId=" + sessionId);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<Eventlog> events = service.replay(sessionId);
        result = Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("EventController.replay 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 当前用户的事件列表
     */
    @GetMapping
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
     * 看板统计：按会话聚合各事件类型数量
     */
    @GetMapping("/stats/{sessionId}")
    public Result<Map<String, Object>> sessionStats(@PathVariable String sessionId) {
        log.info("EventController.sessionStats 事件流: 进入, sessionId=" + sessionId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(service.sessionStats(sessionId));
        log.info("EventController.sessionStats 事件流: 返回, 结果: " + result);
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
     * 最近事件
     */
    @GetMapping("/recent/{sessionId}")
    public Result<List<Map<String, Object>>> recentEvents(@PathVariable String sessionId,
                                                          @RequestParam(defaultValue = "10") int limit) {
                                                              log.info("EventController.recentEvents 事件流: 进入, sessionId=" + sessionId + ", limit=" + limit);
                                                              Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<Eventlog> events = service.getRecentEvents(sessionId, limit);
        result = Result.success(events.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("EventController.recentEvents 事件流: 返回, 结果: " + result);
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