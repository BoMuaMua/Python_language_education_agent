package com.python_language_education_agent.risk.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.risk.entity.InterventionPlan;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 干预方案数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class InterventionPlanMapper {

    private final InterventionPlanModel model;

    public InterventionPlanMapper(InterventionPlanModel model) {
        this.model = model;
    }

    /**
     * 按方案 ID 查找
     */
    public InterventionPlan findByPlanId(Integer planId) {
        log.info("InterventionPlanMapper.findByPlanId 事件流: 进入, planId=" + planId);
        InterventionPlan result; // 事件流日志临时变量
        Record<InterventionPlan, Integer> record = model.find(planId);
        result = record != null ? record.toObject() : null;
        log.info("InterventionPlanMapper.findByPlanId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入干预方案，返回 ID
     */
    public Integer insert(InterventionPlan plan) {
        log.info("InterventionPlanMapper.insert 事件流: 进入, plan=" + plan);
        Integer result; // 事件流日志临时变量
        if (plan.getCreateTime() == null) {
            plan.setCreateTime(LocalDateTime.now());
        }
        if (plan.getStatus() == null) {
            plan.setStatus(0);
        }
        Record<InterventionPlan, Integer> record = model.create(plan);
        result = record.getEntity().getPlanId();
        log.info("InterventionPlanMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新干预方案
     */
    public int update(InterventionPlan plan) {
        log.info("InterventionPlanMapper.update 事件流: 进入, plan=" + plan);
        int result; // 事件流日志临时变量
        Record<InterventionPlan, Integer> record = model.update(plan);
        result = record != null ? 1 : 0;
        log.info("InterventionPlanMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按教师 ID 查询方案
     */
    public List<InterventionPlan> findByTeacherId(Integer teacherId) {
        log.info("InterventionPlanMapper.findByTeacherId 事件流: 进入, teacherId=" + teacherId);
        List<InterventionPlan> result; // 事件流日志临时变量
        RecordList<InterventionPlan, Integer> records = model.newQuery()
                .where("teacher_id", teacherId)
                .orderBy("plan_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionPlanMapper.findByTeacherId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionPlanMapper.findByTeacherId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生 ID 查询方案
     */
    public List<InterventionPlan> findByStudentId(Integer studentId) {
        log.info("InterventionPlanMapper.findByStudentId 事件流: 进入, studentId=" + studentId);
        List<InterventionPlan> result; // 事件流日志临时变量
        RecordList<InterventionPlan, Integer> records = model.newQuery()
                .where("student_id", studentId)
                .orderBy("plan_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionPlanMapper.findByStudentId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionPlanMapper.findByStudentId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按状态查询方案
     */
    public List<InterventionPlan> findByStatus(Integer status) {
        log.info("InterventionPlanMapper.findByStatus 事件流: 进入, status=" + status);
        List<InterventionPlan> result; // 事件流日志临时变量
        RecordList<InterventionPlan, Integer> records = model.newQuery()
                .where("status", status)
                .orderBy("plan_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("InterventionPlanMapper.findByStatus 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("InterventionPlanMapper.findByStatus 事件流: 返回, 结果: " + result);
        return result;
    }
}
