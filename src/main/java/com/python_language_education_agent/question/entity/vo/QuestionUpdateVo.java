package com.python_language_education_agent.question.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 题目更新请求参数（VO 包装，避免实体直收）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionUpdateVo {
    /** 题目类型 */
    private String questionType;

    /** 题目内容 */
    private String questionContent;

    /** 题目选项 */
    private String questionOptions;

    /** 题目答案 */
    private String questionAnswer;

    /** 题目答案JSON */
    private String questionAnswerJson;

    /** 题目解析 */
    private String questionAnalysis;

    /** 难度 */
    private Integer difficulty;

    /** 所属章节ID */
    private Integer sectionId;

    /** 建议分数 */
    private Integer suggestionScore;
}
