package com.python_language_education_agent.llm.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 代码审查请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCodeVo {
    /** 待审查代码 */
    private String code;
}