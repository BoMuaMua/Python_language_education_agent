package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.AgentRole;
import com.python_language_education_agent.entity.Eventlog;
import com.python_language_education_agent.entity.EventType;
import com.python_language_education_agent.mapper.EventlogMapper;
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

        return mapper.insert(event);
    }

    /**
     * 记录事件（无角色标识）
     */
    public Integer record(String sessionId, Integer userId, String eventType, String payload, String description) {
        return record(sessionId, userId, eventType, null, payload, description);
    }

    /**
     * 获取事件详情
     */
    public Eventlog getEvent(Integer eventId) {
        Eventlog event = mapper.findByEventId(eventId);
        if (event == null) {
            throw new BusinessException(404, "事件不存在");
        }
        return event;
    }

    /**
     * 事件回放：按会话号回放完整学习过程（时间正序）
     */
    public List<Eventlog> replay(String sessionId) {
        List<Eventlog> events = mapper.findBySessionId(sessionId);
        if (events.isEmpty()) {
            throw new BusinessException(404, "该会话暂无事件记录");
        }
        return events;
    }

    /**
     * 按用户查询事件
     */
    public List<Eventlog> getUserEvents(Integer userId) {
        return mapper.findByUserId(userId);
    }

    /**
     * 按事件类型查询
     */
    public List<Eventlog> getEventsByType(String eventType) {
        return mapper.findByEventType(eventType);
    }

    /**
     * 看板统计：按会话聚合各事件类型数量
     */
    public Map<String, Object> sessionStats(String sessionId) {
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
        return stats;
    }

    /**
     * 用户事件统计
     */
    public Map<String, Object> userStats(Integer userId) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userId", userId);
        stats.put("totalEvents", mapper.countByUserId(userId));
        return stats;
    }

    /**
     * 最近事件（会话内）
     */
    public List<Eventlog> getRecentEvents(String sessionId, int limit) {
        return mapper.findRecentBySessionId(sessionId, limit);
    }
}