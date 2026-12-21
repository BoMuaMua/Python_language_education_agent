package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 风险清单表(教师干预UC-08: 与InterventionPlan一对多关联, 记录触发动作的风险项)
public class RiskChecklist {
    private Integer checklistId;   // 风险项ID
    private Integer planId;        // 关联干预方案ID(InterventionPlan.planId)
    private Integer studentId;     // 目标学生ID
    private Integer unitId;        // 触发动作的语法单元ID(SyntaxUnit.unitId, 可空)
    private Integer riskType;      // 风险类型(1:连续失败, 2:长时间无操作, 3:求助过多, 4:披露等级过高, 5:其他)
    private String riskDetail;     // 风险详情(可空)
    private LocalDateTime createTime; // 记录时间
}
