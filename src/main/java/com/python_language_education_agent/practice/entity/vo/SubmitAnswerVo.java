package com.python_language_education_agent.practice.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 提交练习答案请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAnswerVo {
    /** 题目ID */
    private Integer questionId;

    /** 答案内容 */
    private String answer;

    /** 提示等级，可选 */
    private Integer tipLevel;

    /** 错误类型，可选 */
    private String errorType;
}