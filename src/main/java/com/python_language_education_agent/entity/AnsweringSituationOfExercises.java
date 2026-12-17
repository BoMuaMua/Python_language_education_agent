package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 答题情况表
public class AnsweringSituationOfExercises {
    private Integer answeringSituationId;  // 答题情况ID
    private Integer userId;  // 用户ID
    private Integer exerciseId;  // 练习题ID
    private String answer;  // 用户答案
    private Boolean isCorrect;  // 是否正确
    private LocalDateTime answerTime;  // 答题时间
    private Integer tipLevel;  // 本次披露的提示等级(1-4,0表示未披露)
    private Integer attemptNo;  // 第几次尝试(从1起)
    private String errorType;  // 错因语法单元映射(可空)
}
