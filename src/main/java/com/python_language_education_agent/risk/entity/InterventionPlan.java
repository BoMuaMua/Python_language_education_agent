package com.python_language_education_agent.risk.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 干预方案表(教师干预规划UC-08)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "intervention_plans")
public class InterventionPlan {

    @Primary
    private Integer planId;

    private Integer teacherId;

    private Integer studentId;

    private Integer riskLevel;

    private String content;

    private Integer status;

    private LocalDateTime createTime;
}
