package com.python_language_education_agent.event.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.event.entity.AgentRole;
import com.python_language_education_agent.event.entity.Eventlog;
import com.python_language_education_agent.event.entity.EventType;
import com.python_language_education_agent.event.mapper.EventlogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 事件服务：统一事件记录入口（双环共享）
 * 内环主链路: PLAN → EXECUTE → REVEAL → TUTOR → EVALUATE
 * 外环干预侧: EVENT_STREAM → RISK_SCORE → INSIGHT → INTERVENTION_PLAN
 */
@Service
@Slf4j
public class EventService {

    private final EventlogMapper mapper;

    public EventService(EventlogMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 记录事件（通用入口）
     *
     * @param sessionId 学习会话号
     * @param userId    用户 ID
     * @param eventType 事件类型
     * @param agentRole 环节标识
     * @param payload   事件载荷（JSON 字符串）
     * @param description 事件描述
     * @return 事件 ID
     */
    public Integer record(String sessionId, Integer userId, String eventType, AgentRole agentRole, String payload, String description) {
        log.info("EventService.record 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId + ", eventType=" + eventType + ", agentRole=" + agentRole + ", payload=" + payload + ", description=" + description);
        Integer result; // 事件流日志临时变量
        if (sessionId == null || sessionId.isBlank()) {
            throw new BusinessException("会话号不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        if (eventType == null || eventType.isBlank()) {
            throw new BusinessException("事件类型不能为空");
        }
        // 校验事件类型合法性
        EventType parsed;
        try {
            parsed = EventType.valueOf(eventType);
        } catch (IllegalArgumentException e) {
            log.error("EventService.record 执行出错: " + e.getMessage(), e);
            throw new BusinessException("未知事件类型: " + eventType);
        }

        Eventlog event = new Eventlog();
        event.setSessionId(sessionId);
        event.setUserId(userId);
        event.setEventType(parsed.name());
        event.setAgentRole(agentRole != null ? agentRole.getCode() : AgentRole.NON_MAIN.getCode());
        event.setPayload(payload);
        event.setEventDescription(description);
        event.setEventTime(LocalDateTime.now());
        event.setTimestamp((int) (System.currentTimeMillis() / 1000));

        result = mapper.insert(event);
        log.info("EventService.record 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录事件（无角色标识）
     */
    public Integer record(String sessionId, Integer userId, String eventType, String payload, String description) {
        log.info("EventService.record 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId + ", eventType=" + eventType + ", payload=" + payload + ", description=" + description);
        Integer result; // 事件流日志临时变量
        result = record(sessionId, userId, eventType, null, payload, description);
        log.info("EventService.record 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取事件详情
     */
    public Eventlog getEvent(Integer eventId) {
        log.info("EventService.getEvent 事件流: 进入, eventId=" + eventId);
        Eventlog result; // 事件流日志临时变量
        Eventlog event = mapper.findByEventId(eventId);
        if (event == null) {
            throw new BusinessException(404, "事件不存在");
        }
        result = event;
        log.info("EventService.getEvent 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 事件回放：按会话号回放完整学习过程（时间正序）
     */
    public List<Eventlog> replay(String sessionId) {
        log.info("EventService.replay 事件流: 进入, sessionId=" + sessionId);
        List<Eventlog> result; // 事件流日志临时变量
        List<Eventlog> events = mapper.findBySessionId(sessionId);
        if (events.isEmpty()) {
            throw new BusinessException(404, "该会话暂无事件记录");
        }
        result = events;
        log.info("EventService.replay 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户查询事件
     */
    public List<Eventlog> getUserEvents(Integer userId) {
        log.info("EventService.getUserEvents 事件流: 进入, userId=" + userId);
        List<Eventlog> result; // 事件流日志临时变量
        result = mapper.findByUserId(userId);
        log.info("EventService.getUserEvents 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按事件类型查询
     */
    public List<Eventlog> getEventsByType(String eventType) {
        log.info("EventService.getEventsByType 事件流: 进入, eventType=" + eventType);
        List<Eventlog> result; // 事件流日志临时变量
        result = mapper.findByEventType(eventType);
        log.info("EventService.getEventsByType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 看板统计：按会话聚合各事件类型数量
     */
    public Map<String, Object> sessionStats(String sessionId) {
        log.info("EventService.sessionStats 事件流: 进入, sessionId=" + sessionId);
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("sessionId", sessionId);

        // 主链路五环节
        for (EventType type : new EventType[]{EventType.PLAN, EventType.EXECUTE, EventType.REVEAL, EventType.TUTOR, EventType.EVALUATE}) {
            stats.put(type.name().toLowerCase(), mapper.countBySessionIdAndType(sessionId, type.name()));
        }
        // 外环干预侧
        for (EventType type : new EventType[]{EventType.EVENT_STREAM, EventType.RISK_SCORE, EventType.INSIGHT, EventType.INTERVENTION_PLAN}) {
            stats.put(type.name().toLowerCase(), mapper.countBySessionIdAndType(sessionId, type.name()));
        }

        // 事件总数
        stats.put("total", mapper.findBySessionId(sessionId).size());
        result = stats;
        log.info("EventService.sessionStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 用户事件统计
     */
    public Map<String, Object> userStats(Integer userId) {
        log.info("EventService.userStats 事件流: 进入, userId=" + userId);
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userId", userId);
        stats.put("totalEvents", mapper.countByUserId(userId));
        result = stats;
        log.info("EventService.userStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 最近事件（会话内）
     */
    public List<Eventlog> getRecentEvents(String sessionId, int limit) {
        log.info("EventService.getRecentEvents 事件流: 进入, sessionId=" + sessionId + ", limit=" + limit);
        List<Eventlog> result; // 事件流日志临时变量
        result = mapper.findRecentBySessionId(sessionId, limit);
        log.info("EventService.getRecentEvents 事件流: 返回, 结果: " + result);
        return result;
    }
}