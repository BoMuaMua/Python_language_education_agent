package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 记录答题实验数据请求参数 (E-03)
 * userId 从 UserContext 取, 不在 VO 中。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentAttemptVo {
    /** 实验名称 */
    private String experimentName;
    /** 题目 ID */
    private Integer questionId;
    /** 披露策略: full_disclosure / progressive_disclosure */
    private String strategy;
    /** 是否通过 */
    private Boolean passed;
    /** 提示消耗条数 */
    private Integer hintConsumed;
    /** 答题用时(秒) */
    private Integer timeSpentSec;
    /** 二次尝试是否成功 */
    private Boolean retrySuccess;
    /** 尝试序号 */
    private Integer attemptNo;
}
