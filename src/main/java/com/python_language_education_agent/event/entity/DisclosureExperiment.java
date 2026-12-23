package com.python_language_education_agent.event.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 披露策略量化对照实验记录表 (E-03)
 * <p>
 * 记录 full_disclosure / progressive_disclosure 两种策略下的答题实验数据，
 * 供 ExperimentService 生成对照实验报告。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "disclosure_experiment")
public class DisclosureExperiment {

    @Primary
    private Integer experimentId;

    /** 实验名称 */
    private String experimentName;

    /** 披露策略: full_disclosure / progressive_disclosure */
    private String strategy;

    /** 题目 ID */
    private Integer questionId;

    /** 参与学生 ID */
    private Integer userId;

    /** 是否通过: 1=通过, 0=未通过 */
    private Integer passed;

    /** 提示消耗条数 */
    private Integer hintConsumed;

    /** 答题用时(秒) */
    private Integer timeSpentSec;

    /** 二次尝试是否成功: 1=成功, 0=失败 */
    private Integer retrySuccess;

    /** 尝试序号(第几次尝试) */
    private Integer attemptNo;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
