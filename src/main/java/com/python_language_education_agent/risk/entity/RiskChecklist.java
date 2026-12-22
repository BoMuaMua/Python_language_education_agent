package com.python_language_education_agent.risk.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 风险清单表(教师干预UC-08: 与InterventionPlan一对多关联, 记录触发动作的风险项)
@Data
@NoArgsConstructor
@AllArgsConstructor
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
}
