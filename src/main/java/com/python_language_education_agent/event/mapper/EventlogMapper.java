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
     * 更新事件(按主键 event_id 更新非空字段)
     */
    public Integer update(Eventlog event) {
        log.info("EventlogMapper.update 事件流: 进入, eventId=" + event.getEventId());
        Integer result; // 事件流日志临时变量
        Record<Eventlog, Integer> record = model.update(event);
        result = record.getEntity().getEventId();
        log.info("EventlogMapper.update 事件流: 返回, 结果: " + result);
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
    public List<Eventlog> findBySessionId(Integer sessionId) {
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
    public List<Eventlog> findBySessionIdAndType(Integer sessionId, String eventType) {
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
    public long countBySessionIdAndType(Integer sessionId, String eventType) {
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
    public List<Eventlog> findRecentBySessionId(Integer sessionId, int limit) {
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

    /**
     * 按链路 recordId 查询事件（链路回放用, 按事件时间正序）
     * 链路事件的 event_description 统一带 "[链路 recordId=N] " 前缀, 用 LIKE 前缀匹配;
     * gaarason 的 whereLike(column, value) 会在 value 不含 % 时自动补成 %value%（包含匹配）,
     * 这里传入带前导 % 的值以确保是前缀匹配语义。
     */
    public List<Eventlog> findByRecordId(Integer recordId) {
        log.info("EventlogMapper.findByRecordId 事件流: 进入, recordId=" + recordId);
        List<Eventlog> result; // 事件流日志临时变量
        if (recordId == null) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findByRecordId 事件流: 返回, 结果: " + result);
            return result;
        }
        // 链路描述前缀: "[链路 recordId=N] "
        String prefix = "[链路 recordId=" + recordId + "]";
        RecordList<Eventlog, Integer> records = model.newQuery()
                .whereLike("event_description", prefix)
                .orderBy("event_time", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findByRecordId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findByRecordId 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }

    /**
     * 统计某事件类型总数（看板用）
     */
    public long countByEventType(String eventType) {
        log.info("EventlogMapper.countByEventType 事件流: 进入, eventType=" + eventType);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("event_type", eventType)
                .aggregate(AggregatesType.count, "event_id");
        log.info("EventlogMapper.countByEventType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询全部链路事件（教师端流程记录用, 仅取 event_description 带 "[链路 recordId=" 前缀的记录, 按事件时间正序）
     */
    public List<Eventlog> findAllChainEvents() {
        log.info("EventlogMapper.findAllChainEvents 事件流: 进入");
        List<Eventlog> result; // 事件流日志临时变量
        RecordList<Eventlog, Integer> records = model.newQuery()
                .whereLike("event_description", "[链路 recordId=")
                .orderBy("event_time", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("EventlogMapper.findAllChainEvents 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("EventlogMapper.findAllChainEvents 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }
}