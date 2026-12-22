package com.python_language_education_agent.risk.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 创建干预方案请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePlanVo {
    /** 学生ID */
    private Integer studentId;

    /** 风险等级 */
    private Integer riskLevel;

    /** 方案内容，可选 */
    private String content;
}