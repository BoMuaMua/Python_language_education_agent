package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

import java.time.LocalDateTime;

// 答题情况表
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

    public Integer getAnsweringSituationId() { return answeringSituationId; }
    public void setAnsweringSituationId(Integer answeringSituationId) { this.answeringSituationId = answeringSituationId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getExerciseId() { return exerciseId; }
    public void setExerciseId(Integer exerciseId) { this.exerciseId = exerciseId; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }

    public LocalDateTime getAnswerTime() { return answerTime; }
    public void setAnswerTime(LocalDateTime answerTime) { this.answerTime = answerTime; }

    public Integer getTipLevel() { return tipLevel; }
    public void setTipLevel(Integer tipLevel) { this.tipLevel = tipLevel; }

    public Integer getAttemptNo() { return attemptNo; }
    public void setAttemptNo(Integer attemptNo) { this.attemptNo = attemptNo; }

    public String getErrorType() { return errorType; }
    public void setErrorType(String errorType) { this.errorType = errorType; }
}
