package com.python_language_education_agent.sandbox.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.sandbox.entity.ToolInterceptLog;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 工具拦截日志数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class ToolInterceptLogMapper {

    private final ToolInterceptLogModel model;

    public ToolInterceptLogMapper(ToolInterceptLogModel model) {
        this.model = model;
    }

    /**
     * 插入拦截日志，返回日志 ID
     */
    public Integer insert(ToolInterceptLog logEntry) {
        log.info("ToolInterceptLogMapper.insert 事件流: 进入, log=" + logEntry);
        Integer result; // 事件流日志临时变量
        if (logEntry.getCreatedAt() == null) {
            logEntry.setCreatedAt(LocalDateTime.now());
        }
        Record<ToolInterceptLog, Integer> record = model.create(logEntry);
        result = record.getEntity().getLogId();
        log.info("ToolInterceptLogMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户查询拦截日志
     */
    public List<ToolInterceptLog> findByUserId(Integer userId) {
        log.info("ToolInterceptLogMapper.findByUserId 事件流: 进入, userId=" + userId);
        List<ToolInterceptLog> result; // 事件流日志临时变量
        RecordList<ToolInterceptLog, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("log_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("ToolInterceptLogMapper.findByUserId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("ToolInterceptLogMapper.findByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统计某拦截状态的数量（intercepted: 1=拦截, 0=放行）
     */
    public int countByIntercepted(Integer intercepted) {
        log.info("ToolInterceptLogMapper.countByIntercepted 事件流: 进入, intercepted=" + intercepted);
        int result; // 事件流日志临时变量
        result = model.newQuery()
                .where("intercepted", intercepted)
                .aggregate(gaarason.database.appointment.AggregatesType.count, "log_id");
        log.info("ToolInterceptLogMapper.countByIntercepted 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询全部拦截日志(按日志ID倒序, 教师/超管统计视角)
     */
    public List<ToolInterceptLog> findAll() {
        log.info("ToolInterceptLogMapper.findAll 事件流: 进入");
        List<ToolInterceptLog> result; // 事件流日志临时变量
        RecordList<ToolInterceptLog, Integer> records = model.newQuery()
                .orderBy("log_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("ToolInterceptLogMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("ToolInterceptLogMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户和拦截状态查询
     */
    public List<ToolInterceptLog> findByUserIdAndIntercepted(Integer userId, Integer intercepted) {
        log.info("ToolInterceptLogMapper.findByUserIdAndIntercepted 事件流: 进入, userId=" + userId + ", intercepted=" + intercepted);
        List<ToolInterceptLog> result; // 事件流日志临时变量
        RecordList<ToolInterceptLog, Integer> records = model.newQuery()
                .where("user_id", userId)
                .where("intercepted", intercepted)
                .orderBy("log_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("ToolInterceptLogMapper.findByUserIdAndIntercepted 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("ToolInterceptLogMapper.findByUserIdAndIntercepted 事件流: 返回, 结果: " + result);
        return result;
    }
}
