package com.python_language_education_agent.risk.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.risk.entity.InterventionWriteback;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 干预回写数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class InterventionWritebackMapper {

    private final InterventionWritebackModel model;

    public InterventionWritebackMapper(InterventionWritebackModel model) {
        this.model = model;
    }

    /**
     * 插入回写记录，返回 ID
     */
    public Integer insert(InterventionWriteback writeback) {
        log.info("InterventionWritebackMapper.insert 事件流: 进入, writeback=" + writeback);
        Integer result; // 事件流日志临时变量
        if (writeback.getCreatedAt() == null) {
            writeback.setCreatedAt(LocalDateTime.now());
        }
        Record<InterventionWriteback, Integer> record = model.create(writeback);
        result = record.getEntity().getWritebackId();
        log.info("InterventionWritebackMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生 ID 查询回写记录（按 created_at 倒序）
     */
    public List<InterventionWriteback> findByStudentId(Integer studentId) {
        log.info("InterventionWritebackMapper.findByStudentId 事件流: 进入, studentId=" + studentId);
        List<InterventionWriteback> result; // 事件流日志临时变量
        RecordList<InterventionWriteback, Integer> records = model.newQuery()
                .where("student_id", studentId)
                .orderBy("created_at", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionWritebackMapper.findByStudentId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionWritebackMapper.findByStudentId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生 ID 查询未应用的回写记录 (applied=0)
     */
    public List<InterventionWriteback> findUnappliedByStudent(Integer studentId) {
        log.info("InterventionWritebackMapper.findUnappliedByStudent 事件流: 进入, studentId=" + studentId);
        List<InterventionWriteback> result; // 事件流日志临时变量
        RecordList<InterventionWriteback, Integer> records = model.newQuery()
                .where("student_id", studentId)
                .where("applied", 0)
                .orderBy("created_at", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionWritebackMapper.findUnappliedByStudent 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionWritebackMapper.findUnappliedByStudent 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 标记回写记录已应用 (applied=1, applied_at=now)
     */
    public void updateApplied(Integer writebackId) {
        log.info("InterventionWritebackMapper.updateApplied 事件流: 进入, writebackId=" + writebackId);
        InterventionWriteback update = new InterventionWriteback();
        update.setWritebackId(writebackId);
        update.setApplied(1);
        update.setAppliedAt(LocalDateTime.now());
        model.update(update);
        log.info("InterventionWritebackMapper.updateApplied 事件流: 返回");
    }

    /**
     * 查询全部回写记录
     */
    public List<InterventionWriteback> findAll() {
        log.info("InterventionWritebackMapper.findAll 事件流: 进入");
        List<InterventionWriteback> result; // 事件流日志临时变量
        RecordList<InterventionWriteback, Integer> records = model.newQuery()
                .orderBy("writeback_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionWritebackMapper.findAll 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionWritebackMapper.findAll 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按教师 ID 查询回写记录
     */
    public List<InterventionWriteback> findByTeacherId(Integer teacherId) {
        log.info("InterventionWritebackMapper.findByTeacherId 事件流: 进入, teacherId=" + teacherId);
        List<InterventionWriteback> result; // 事件流日志临时变量
        RecordList<InterventionWriteback, Integer> records = model.newQuery()
                .where("teacher_id", teacherId)
                .orderBy("created_at", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionWritebackMapper.findByTeacherId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionWritebackMapper.findByTeacherId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新效果数据
     */
    public void updateEffect(Integer writebackId, java.math.BigDecimal afterRiskScore, java.math.BigDecimal afterPassRate) {
        log.info("InterventionWritebackMapper.updateEffect 事件流: 进入, writebackId=" + writebackId);
        InterventionWriteback update = new InterventionWriteback();
        update.setWritebackId(writebackId);
        update.setAfterRiskScore(afterRiskScore);
        update.setAfterPassRate(afterPassRate);
        model.update(update);
        log.info("InterventionWritebackMapper.updateEffect 事件流: 返回");
    }

    /**
     * 按 writebackId 查找
     */
    public InterventionWriteback findByWritebackId(Integer writebackId) {
        log.info("InterventionWritebackMapper.findByWritebackId 事件流: 进入, writebackId=" + writebackId);
        InterventionWriteback result; // 事件流日志临时变量
        Record<InterventionWriteback, Integer> record = model.find(writebackId);
        result = record != null ? record.toObject() : null;
        log.info("InterventionWritebackMapper.findByWritebackId 事件流: 返回, 结果: " + result);
        return result;
    }
}
