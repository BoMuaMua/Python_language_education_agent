package com.python_language_education_agent.event.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.event.entity.Eventlog;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 事件记录数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class EventlogMapper {

    private final EventlogModel model;

    public EventlogMapper(EventlogModel model) {
        this.model = model;
    }

    /**
     * 按事件 ID 查找
     */
    public Eventlog findByEventId(Integer eventId) {
        log.info("EventlogMapper.findByEventId 事件流: 进入, eventId=" + eventId);
        Eventlog result; // 事件流日志临时变量
        Record<Eventlog, Integer> record = model.find(eventId);
        result = record != null ? record.toObject() : null;
        log.info("EventlogMapper.findByEventId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入事件，返回事件 ID
     */
    public Integer insert(Eventlog event) {
        log.info("EventlogMapper.insert 事件流: 进入, event=" + event);
        Integer result; // 事件流日志临时变量
        if (event.getEventTime() == null) {
            event.setEventTime(LocalDateTime.now());
        }
        if (event.getTimestamp() == null) {
            event.setTimestamp((int) (System.currentTimeMillis() / 1000));
        }
        Record<Eventlog, Integer> record = model.create(event);
        result = record.getEntity().getEventId();
        log.info("EventlogMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话号查询事件（回放用，按事件 ID 升序）
     */
    public List<Eventlog> findBySessionId(String sessionId) {
        log.info("EventlogMapper.findBySessionId 事件流: 进入, sessionId=" + sessionId);
        List<Eventlog> result; // 事件流日志临时变量
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findBySessionId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findBySessionId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户 ID 查询事件
     */
    public List<Eventlog> findByUserId(Integer userId) {
        log.info("EventlogMapper.findByUserId 事件流: 进入, userId=" + userId);
        List<Eventlog> result; // 事件流日志临时变量
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findByUserId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按事件类型查询
     */
    public List<Eventlog> findByEventType(String eventType) {
        log.info("EventlogMapper.findByEventType 事件流: 进入, eventType=" + eventType);
        List<Eventlog> result; // 事件流日志临时变量
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("event_type", eventType)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findByEventType 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findByEventType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话号 + 事件类型查询
     */
    public List<Eventlog> findBySessionIdAndType(String sessionId, String eventType) {
        log.info("EventlogMapper.findBySessionIdAndType 事件流: 进入, sessionId=" + sessionId + ", eventType=" + eventType);
        List<Eventlog> result; // 事件流日志临时变量
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .where("event_type", eventType)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findBySessionIdAndType 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findBySessionIdAndType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计某会话按事件类型的数量（看板用）
     */
    public long countBySessionIdAndType(String sessionId, String eventType) {
        log.info("EventlogMapper.countBySessionIdAndType 事件流: 进入, sessionId=" + sessionId + ", eventType=" + eventType);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("session_id", sessionId)
                .where("event_type", eventType)
                .aggregate(AggregatesType.count, "event_id");
        log.info("EventlogMapper.countBySessionIdAndType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计用户事件总数（看板用）
     */
    public long countByUserId(Integer userId) {
        log.info("EventlogMapper.countByUserId 事件流: 进入, userId=" + userId);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("user_id", userId)
                .aggregate(AggregatesType.count, "event_id");
        log.info("EventlogMapper.countByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话号查询最近 N 条事件（倒序）
     */
    public List<Eventlog> findRecentBySessionId(String sessionId, int limit) {
        log.info("EventlogMapper.findRecentBySessionId 事件流: 进入, sessionId=" + sessionId + ", limit=" + limit);
        List<Eventlog> result; // 事件流日志临时变量
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .orderBy("event_id", OrderBy.DESC)
                .limit(limit)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findRecentBySessionId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findRecentBySessionId 事件流: 返回, 结果: " + result);
        return result;
    }
}