package com.python_language_education_agent.question.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 大模型渐进式引导提示请求参数
 * 后端把题目和引导等级喂给大模型, 由大模型生成不含答案的渐进式引导提示
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuideTipVo {
    /** 题目ID */
    private Integer questionId;

    /** 引导等级(1-4): 等级越高引导越直接, 但始终不给出正确答案 */
    private Integer tipLevel;
}
