package com.python_language_education_agent.risk.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建干预回写请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WritebackCreateVo {
    /** 学生ID */
    private Integer studentId;
    /** 策略调整描述 */
    private String strategyAdjust;
    /** 起始等级覆盖(1-4) */
    private Integer startLevelOverride;
    /** 检查点奖励(分钟) */
    private Integer checkpointBonus;
}
