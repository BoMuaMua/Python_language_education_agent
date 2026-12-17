package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 干预方案表(教师干预规划UC-08)
public class InterventionPlan {
    private Integer planId;  // 方案ID
    private Integer teacherId;  // 干预教师ID
    private Integer studentId;  // 目标学生ID
    private Integer riskLevel;  // 风险等级(1:低,2:中,3:高)
    private String content;  // 干预方案内容
    private Integer status;  // 状态(0:草稿,1:已下发,2:已完成)
    private LocalDateTime createTime;  // 创建时间
}
