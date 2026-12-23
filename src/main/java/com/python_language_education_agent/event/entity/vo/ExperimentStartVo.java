package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 创建对照实验请求参数 (E-03)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentStartVo {
    /** 实验名称 */
    private String experimentName;
    /** 题目 ID 列表 */
    private List<Integer> questionIds;
    /** 参与学生 ID 列表 */
    private List<Integer> userIds;
    /** 披露策略: full_disclosure(一次性完整提示) / progressive_disclosure(渐进式披露) */
    private String strategy;
}
