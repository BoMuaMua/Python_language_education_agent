package com.python_language_education_agent.sandbox.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.sandbox.entity.SandboxRun;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 代码运行记录数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class SandboxRunMapper {

    private final SandboxRunModel model;

    public SandboxRunMapper(SandboxRunModel model) {
        this.model = model;
    }

    /**
     * 按运行 ID 查找
     */
    public SandboxRun findByRunId(Integer runId) {
        log.info("SandboxRunMapper.findByRunId 事件流: 进入, runId=" + runId);
        SandboxRun result; // 事件流日志临时变量
        Record<SandboxRun, Integer> record = model.find(runId);
        result = record != null ? record.toObject() : null;
        log.info("SandboxRunMapper.findByRunId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入运行记录，返回运行 ID
     */
    public Integer insert(SandboxRun run) {
        log.info("SandboxRunMapper.insert 事件流: 进入, run=" + run);
        Integer result; // 事件流日志临时变量
        if (run.getRunTime() == null) {
            run.setRunTime(LocalDateTime.now());
        }
        if (run.getStatus() == null) {
            run.setStatus(0);
        }
        Record<SandboxRun, Integer> record = model.create(run);
        result = record.getEntity().getRunId();
        log.info("SandboxRunMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新运行记录（按主键）
     */
    public int update(SandboxRun run) {
        log.info("SandboxRunMapper.update 事件流: 进入, run=" + run);
        int result; // 事件流日志临时变量
        Record<SandboxRun, Integer> record = model.update(run);
        result = record != null ? 1 : 0;
        log.info("SandboxRunMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话号查询运行记录
     */
    public List<SandboxRun> findBySessionId(Integer sessionId) {
        log.info("SandboxRunMapper.findBySessionId 事件流: 进入, sessionId=" + sessionId);
        List<SandboxRun> result; // 事件流日志临时变量
        RecordList<SandboxRun, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .orderBy("run_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("SandboxRunMapper.findBySessionId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("SandboxRunMapper.findBySessionId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户查询运行记录
     */
    public List<SandboxRun> findByUserId(Integer userId) {
        log.info("SandboxRunMapper.findByUserId 事件流: 进入, userId=" + userId);
        List<SandboxRun> result; // 事件流日志临时变量
        RecordList<SandboxRun, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("run_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("SandboxRunMapper.findByUserId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("SandboxRunMapper.findByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按语法单元查询运行记录
     */
    public List<SandboxRun> findByUnitId(Integer unitId) {
        log.info("SandboxRunMapper.findByUnitId 事件流: 进入, unitId=" + unitId);
        List<SandboxRun> result; // 事件流日志临时变量
        RecordList<SandboxRun, Integer> records = model.newQuery()
                .where("unit_id", unitId)
                .orderBy("run_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("SandboxRunMapper.findByUnitId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("SandboxRunMapper.findByUnitId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按状态统计（评估环用：成功/失败/超时计数）
     */
    public long countBySessionIdAndStatus(Integer sessionId, Integer status) {
        log.info("SandboxRunMapper.countBySessionIdAndStatus 事件流: 进入, sessionId=" + sessionId + ", status=" + status);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("session_id", sessionId)
                .where("status", status)
                .aggregate(gaarason.database.appointment.AggregatesType.count, "run_id");
        log.info("SandboxRunMapper.countBySessionIdAndStatus 事件流: 返回, 结果: " + result);
        return result;
    }
}
