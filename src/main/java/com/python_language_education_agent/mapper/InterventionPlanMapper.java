package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.InterventionPlan;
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
public class InterventionPlanMapper {

    private final InterventionPlanModel model;

    public InterventionPlanMapper(InterventionPlanModel model) {
        this.model = model;
    }

    /**
     * 按方案 ID 查找
     */
    public InterventionPlan findByPlanId(Integer planId) {
        Record<InterventionPlan, Integer> record = model.find(planId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 插入干预方案，返回 ID
     */
    public Integer insert(InterventionPlan plan) {
        if (plan.getCreateTime() == null) {
            plan.setCreateTime(LocalDateTime.now());
        }
        if (plan.getStatus() == null) {
            plan.setStatus(0);
        }
        Record<InterventionPlan, Integer> record = model.create(plan);
        return record.getEntity().getPlanId();
    }

    /**
     * 更新干预方案
     */
    public int update(InterventionPlan plan) {
        Record<InterventionPlan, Integer> record = model.update(plan);
        return record != null ? 1 : 0;
    }

    /**
     * 按教师 ID 查询方案
     */
    public List<InterventionPlan> findByTeacherId(Integer teacherId) {
        RecordList<InterventionPlan, Integer> records = model.newQuery()
                .where("teacher_id", teacherId)
                .orderBy("plan_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按学生 ID 查询方案
     */
    public List<InterventionPlan> findByStudentId(Integer studentId) {
        RecordList<InterventionPlan, Integer> records = model.newQuery()
                .where("student_id", studentId)
                .orderBy("plan_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按状态查询方案
     */
    public List<InterventionPlan> findByStatus(Integer status) {
        RecordList<InterventionPlan, Integer> records = model.newQuery()
                .where("status", status)
                .orderBy("plan_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }
}
