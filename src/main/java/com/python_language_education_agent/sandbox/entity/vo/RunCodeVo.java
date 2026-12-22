package com.python_language_education_agent.sandbox.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 代码运行请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RunCodeVo {
    /** 学习会话ID */
    private String sessionId;

    /** 代码内容 */
    private String code;

    /** 语法单元ID，可选 */
    private Integer unitId;

    /** 题目ID，可选 */
    private Integer questionId;
}