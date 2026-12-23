package com.python_language_education_agent.event.mapper;

import com.python_language_education_agent.event.entity.RequestQueueLog;
import gaarason.database.appointment.AggregatesType;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 请求队列日志数据访问（gaarason ORM）
 */
@Repository
@Slf4j
public class RequestQueueLogMapper {

    private final RequestQueueLogModel model;

    public RequestQueueLogMapper(RequestQueueLogModel model) {
        this.model = model;
    }

    /**
     * 插入队列日志，返回日志 ID
     */
    public Integer insert(RequestQueueLog queueLog) {
        log.info("RequestQueueLogMapper.insert 事件流: 进入, queueLog=" + queueLog);
        Integer result; // 事件流日志临时变量
        if (queueLog.getCreatedAt() == null) {
            queueLog.setCreatedAt(LocalDateTime.now());
        }
        Record<RequestQueueLog, Integer> record = model.create(queueLog);
        result = record.getEntity().getReqId();
        log.info("RequestQueueLogMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按去重键查找（用于去重判断）
     */
    public RequestQueueLog findByDedupKey(String dedupKey) {
        log.info("RequestQueueLogMapper.findByDedupKey 事件流: 进入, dedupKey=" + dedupKey);
        RequestQueueLog result; // 事件流日志临时变量
        RecordList<RequestQueueLog, Integer> records = model.newQuery()
                .where("dedup_key", dedupKey)
                .orderBy("req_id", OrderBy.DESC)
                .limit(1)
                .get();
        if (records == null || records.isEmpty()) {
            result = null;
        } else {
            result = records.toObjectList().get(0);
        }
        log.info("RequestQueueLogMapper.findByDedupKey 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按队列类型统计数量
     */
    public long countByQueueType(String queueType) {
        log.info("RequestQueueLogMapper.countByQueueType 事件流: 进入, queueType=" + queueType);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("queue_type", queueType)
                .aggregate(AggregatesType.count, "req_id");
        log.info("RequestQueueLogMapper.countByQueueType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询最近 N 条队列日志（倒序）
     */
    public List<RequestQueueLog> findRecent(int limit) {
        log.info("RequestQueueLogMapper.findRecent 事件流: 进入, limit=" + limit);
        List<RequestQueueLog> result; // 事件流日志临时变量
        RecordList<RequestQueueLog, Integer> records = model.newQuery()
                .orderBy("req_id", OrderBy.DESC)
                .limit(limit)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
        } else {
            result = records.toObjectList();
        }
        log.info("RequestQueueLogMapper.findRecent 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }

    /**
     * 更新处理状态和等待时间
     */
    public Integer update(Integer reqId, Integer processed, Integer waitMs) {
        log.info("RequestQueueLogMapper.update 事件流: 进入, reqId=" + reqId);
        Integer result; // 事件流日志临时变量
        RequestQueueLog entity = new RequestQueueLog();
        entity.setReqId(reqId);
        entity.setProcessed(processed);
        entity.setWaitMs(waitMs);
        Record<RequestQueueLog, Integer> record = model.update(entity);
        result = record.getEntity().getReqId();
        log.info("RequestQueueLogMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }
}
