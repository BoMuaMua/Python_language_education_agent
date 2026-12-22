package com.python_language_education_agent.risk.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 风险记录请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordRiskVo {
    /** 干预方案ID */
    private Integer planId;

    /** 学生ID */
    private Integer studentId;

    /** 语法单元ID，可选 */
    private Integer unitId;

    /** 风险类型 */
    private Integer riskType;

    /** 风险详情，可选 */
    private String riskDetail;
}