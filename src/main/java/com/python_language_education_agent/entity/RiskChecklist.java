package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

import java.time.LocalDateTime;

// 风险清单表(教师干预UC-08: 与InterventionPlan一对多关联, 记录触发动作的风险项)
@Table(name = "risk_checklists")
public class RiskChecklist {

    @Primary
    private Integer checklistId;

    private Integer planId;

    private Integer studentId;

    private Integer unitId;

    private Integer riskType;

    private String riskDetail;

    private LocalDateTime createTime;

    public Integer getChecklistId() { return checklistId; }
    public void setChecklistId(Integer checklistId) { this.checklistId = checklistId; }

    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public Integer getRiskType() { return riskType; }
    public void setRiskType(Integer riskType) { this.riskType = riskType; }

    public String getRiskDetail() { return riskDetail; }
    public void setRiskDetail(String riskDetail) { this.riskDetail = riskDetail; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
