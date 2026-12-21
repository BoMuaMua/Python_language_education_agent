package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.Eventlog;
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
public class EventlogMapper {

    private final EventlogModel model;

    public EventlogMapper(EventlogModel model) {
        this.model = model;
    }

    /**
     * 按事件 ID 查找
     */
    public Eventlog findByEventId(Integer eventId) {
        Record<Eventlog, Integer> record = model.find(eventId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 插入事件，返回事件 ID
     */
    public Integer insert(Eventlog event) {
        if (event.getEventTime() == null) {
            event.setEventTime(LocalDateTime.now());
        }
        if (event.getTimestamp() == null) {
            event.setTimestamp((int) (System.currentTimeMillis() / 1000));
        }
        Record<Eventlog, Integer> record = model.create(event);
        return record.getEntity().getEventId();
    }

    /**
     * 按会话号查询事件（回放用，按事件 ID 升序）
     */
    public List<Eventlog> findBySessionId(String sessionId) {
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按用户 ID 查询事件
     */
    public List<Eventlog> findByUserId(Integer userId) {
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按事件类型查询
     */
    public List<Eventlog> findByEventType(String eventType) {
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("event_type", eventType)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按会话号 + 事件类型查询
     */
    public List<Eventlog> findBySessionIdAndType(String sessionId, String eventType) {
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .where("event_type", eventType)
                .orderBy("event_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 统计某会话按事件类型的数量（看板用）
     */
    public long countBySessionIdAndType(String sessionId, String eventType) {
        return model.newQuery()
                .where("session_id", sessionId)
                .where("event_type", eventType)
                .aggregate(AggregatesType.count, "event_id");
    }

    /**
     * 统计用户事件总数（看板用）
     */
    public long countByUserId(Integer userId) {
        return model.newQuery()
                .where("user_id", userId)
                .aggregate(AggregatesType.count, "event_id");
    }

    /**
     * 按会话号查询最近 N 条事件（倒序）
     */
    public List<Eventlog> findRecentBySessionId(String sessionId, int limit) {
        RecordList<Eventlog, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .orderBy("event_id", OrderBy.DESC)
                .limit(limit)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}