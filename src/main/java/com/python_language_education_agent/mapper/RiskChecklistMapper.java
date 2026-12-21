package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.RiskChecklist;
import gaarason.database.appointment.OrderBy;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 风险清单数据访问 (gaarason ORM)
 */
@Repository
public class RiskChecklistMapper {

    private final RiskChecklistModel model;

    public RiskChecklistMapper(RiskChecklistModel model) {
        this.model = model;
    }

    /**
     * 按清单 ID 查找
     */
    public RiskChecklist findByChecklistId(Integer checklistId) {
        Record<RiskChecklist, Integer> record = model.find(checklistId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 插入风险项，返回 ID
     */
    public Integer insert(RiskChecklist checklist) {
        if (checklist.getCreateTime() == null) {
            checklist.setCreateTime(LocalDateTime.now());
        }
        Record<RiskChecklist, Integer> record = model.create(checklist);
        return record.getEntity().getChecklistId();
    }

    /**
     * 按干预方案 ID 查询风险项
     */
    public List<RiskChecklist> findByPlanId(Integer planId) {
        RecordList<RiskChecklist, Integer> records = model.newQuery()
                .where("plan_id", planId)
                .orderBy("checklist_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按学生 ID 查询风险项
     */
    public List<RiskChecklist> findByStudentId(Integer studentId) {
        RecordList<RiskChecklist, Integer> records = model.newQuery()
                .where("student_id", studentId)
                .orderBy("checklist_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按风险类型统计
     */
    public long countByStudentIdAndType(Integer studentId, Integer riskType) {
        return model.newQuery()
                .where("student_id", studentId)
                .where("risk_type", riskType)
                .aggregate(gaarason.database.appointment.AggregatesType.count, "checklist_id");
    }
}
