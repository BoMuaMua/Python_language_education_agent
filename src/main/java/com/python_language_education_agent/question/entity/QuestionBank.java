package com.python_language_education_agent.question.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 题库表
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "question_banks")
public class QuestionBank {

    @Primary
    private Integer questionId;

    private String questionType;

    private String questionContent;

    private String questionOptions;

    private String questionAnswer;

    private String questionAnswerJson;

    private String questionAnalysis;

    private Integer difficulty;

    private Integer sectionId;

    private String tip1;

    private String tip2;

    private String tip3;

    private String tip4;

    private Integer suggestionScore;

    private Integer chapId;
}
