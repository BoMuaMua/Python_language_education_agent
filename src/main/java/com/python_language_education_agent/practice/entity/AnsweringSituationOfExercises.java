package com.python_language_education_agent.practice.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 答题情况表
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "answering_situations")
public class AnsweringSituationOfExercises {

    @Primary
    private Integer answeringSituationId;

    private Integer userId;

    private Integer exerciseId;

    private String answer;

    private Boolean isCorrect;

    private LocalDateTime answerTime;

    private Integer tipLevel;

    private Integer attemptNo;

    private String errorType;
}
