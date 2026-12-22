package com.python_language_education_agent.risk.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.risk.entity.RiskChecklist;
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
@Slf4j
public class RiskChecklistMapper {

    private final RiskChecklistModel model;

    public RiskChecklistMapper(RiskChecklistModel model) {
        this.model = model;
    }

    /**
     * 按清单 ID 查找
     */
    public RiskChecklist findByChecklistId(Integer checklistId) {
        log.info("RiskChecklistMapper.findByChecklistId 事件流: 进入, checklistId=" + checklistId);
        RiskChecklist result; // 事件流日志临时变量
        Record<RiskChecklist, Integer> record = model.find(checklistId);
        result = record != null ? record.toObject() : null;
        log.info("RiskChecklistMapper.findByChecklistId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入风险项，返回 ID
     */
    public Integer insert(RiskChecklist checklist) {
        log.info("RiskChecklistMapper.insert 事件流: 进入, checklist=" + checklist);
        Integer result; // 事件流日志临时变量
        if (checklist.getCreateTime() == null) {
            checklist.setCreateTime(LocalDateTime.now());
        }
        Record<RiskChecklist, Integer> record = model.create(checklist);
        result = record.getEntity().getChecklistId();
        log.info("RiskChecklistMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按干预方案 ID 查询风险项
     */
    public List<RiskChecklist> findByPlanId(Integer planId) {
        log.info("RiskChecklistMapper.findByPlanId 事件流: 进入, planId=" + planId);
        List<RiskChecklist> result; // 事件流日志临时变量
        RecordList<RiskChecklist, Integer> records = model.newQuery()
                .where("plan_id", planId)
                .orderBy("checklist_id", OrderBy.ASC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("RiskChecklistMapper.findByPlanId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("RiskChecklistMapper.findByPlanId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生 ID 查询风险项
     */
    public List<RiskChecklist> findByStudentId(Integer studentId) {
        log.info("RiskChecklistMapper.findByStudentId 事件流: 进入, studentId=" + studentId);
        List<RiskChecklist> result; // 事件流日志临时变量
        RecordList<RiskChecklist, Integer> records = model.newQuery()
                .where("student_id", studentId)
                .orderBy("checklist_id", OrderBy.DESC)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("RiskChecklistMapper.findByStudentId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("RiskChecklistMapper.findByStudentId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按风险类型统计
     */
    public long countByStudentIdAndType(Integer studentId, Integer riskType) {
        log.info("RiskChecklistMapper.countByStudentIdAndType 事件流: 进入, studentId=" + studentId + ", riskType=" + riskType);
        long result; // 事件流日志临时变量
        result = model.newQuery()
                .where("student_id", studentId)
                .where("risk_type", riskType)
                .aggregate(gaarason.database.appointment.AggregatesType.count, "checklist_id");
        log.info("RiskChecklistMapper.countByStudentIdAndType 事件流: 返回, 结果: " + result);
        return result;
    }
}
