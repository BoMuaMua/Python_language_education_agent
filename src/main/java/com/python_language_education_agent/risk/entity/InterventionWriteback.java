package com.python_language_education_agent.risk.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 干预回写记录实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "intervention_writeback")
public class InterventionWriteback {

    @Primary
    private Integer writebackId;

    private Integer studentId;

    private Integer teacherId;

    private BigDecimal beforeRiskScore;

    private BigDecimal afterRiskScore;

    private BigDecimal beforePassRate;

    private BigDecimal afterPassRate;

    private String strategyAdjust;

    private Integer startLevelOverride;

    private Integer checkpointBonus;

    private Integer applied;

    private LocalDateTime createdAt;

    private LocalDateTime appliedAt;
}
