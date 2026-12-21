package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.SandboxRun;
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
public class SandboxRunMapper {

    private final SandboxRunModel model;

    public SandboxRunMapper(SandboxRunModel model) {
        this.model = model;
    }

    /**
     * 按运行 ID 查找
     */
    public SandboxRun findByRunId(Integer runId) {
        Record<SandboxRun, Integer> record = model.find(runId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 插入运行记录，返回运行 ID
     */
    public Integer insert(SandboxRun run) {
        if (run.getRunTime() == null) {
            run.setRunTime(LocalDateTime.now());
        }
        if (run.getStatus() == null) {
            run.setStatus(0);
        }
        Record<SandboxRun, Integer> record = model.create(run);
        return record.getEntity().getRunId();
    }

    /**
     * 更新运行记录（按主键）
     */
    public int update(SandboxRun run) {
        Record<SandboxRun, Integer> record = model.update(run);
        return record != null ? 1 : 0;
    }

    /**
     * 按会话号查询运行记录
     */
    public List<SandboxRun> findBySessionId(String sessionId) {
        RecordList<SandboxRun, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .orderBy("run_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按用户查询运行记录
     */
    public List<SandboxRun> findByUserId(Integer userId) {
        RecordList<SandboxRun, Integer> records = model.newQuery()
                .where("user_id", userId)
                .orderBy("run_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按语法单元查询运行记录
     */
    public List<SandboxRun> findByUnitId(Integer unitId) {
        RecordList<SandboxRun, Integer> records = model.newQuery()
                .where("unit_id", unitId)
                .orderBy("run_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按状态统计（评估环用：成功/失败/超时计数）
     */
    public long countBySessionIdAndStatus(String sessionId, Integer status) {
        return model.newQuery()
                .where("session_id", sessionId)
                .where("status", status)
                .aggregate(gaarason.database.appointment.AggregatesType.count, "run_id");
    }
}
