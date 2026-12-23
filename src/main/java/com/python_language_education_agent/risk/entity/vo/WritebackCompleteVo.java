package com.python_language_education_agent.risk.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 完成干预回写请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WritebackCompleteVo {
    /** 干预后风险评分 */
    private BigDecimal afterRiskScore;
    /** 干预后通过率 */
    private BigDecimal afterPassRate;
}
