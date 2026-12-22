package com.python_language_education_agent.llm.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 学情分析请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyzeStudentVo {
    /** 学情数据 */
    private String studentData;
}