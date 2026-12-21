package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

// 题库表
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

    private String grammarUnit;

    private String tip1;

    private String tip2;

    private String tip3;

    private String tip4;

    private Integer suggestionScore;

    private Integer chapId;

    public Integer getQuestionId() { return questionId; }
    public void setQuestionId(Integer questionId) { this.questionId = questionId; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getQuestionContent() { return questionContent; }
    public void setQuestionContent(String questionContent) { this.questionContent = questionContent; }

    public String getQuestionOptions() { return questionOptions; }
    public void setQuestionOptions(String questionOptions) { this.questionOptions = questionOptions; }

    public String getQuestionAnswer() { return questionAnswer; }
    public void setQuestionAnswer(String questionAnswer) { this.questionAnswer = questionAnswer; }

    public String getQuestionAnswerJson() { return questionAnswerJson; }
    public void setQuestionAnswerJson(String questionAnswerJson) { this.questionAnswerJson = questionAnswerJson; }

    public String getQuestionAnalysis() { return questionAnalysis; }
    public void setQuestionAnalysis(String questionAnalysis) { this.questionAnalysis = questionAnalysis; }

    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

    public String getGrammarUnit() { return grammarUnit; }
    public void setGrammarUnit(String grammarUnit) { this.grammarUnit = grammarUnit; }

    public String getTip1() { return tip1; }
    public void setTip1(String tip1) { this.tip1 = tip1; }

    public String getTip2() { return tip2; }
    public void setTip2(String tip2) { this.tip2 = tip2; }

    public String getTip3() { return tip3; }
    public void setTip3(String tip3) { this.tip3 = tip3; }

    public String getTip4() { return tip4; }
    public void setTip4(String tip4) { this.tip4 = tip4; }

    public Integer getSuggestionScore() { return suggestionScore; }
    public void setSuggestionScore(Integer suggestionScore) { this.suggestionScore = suggestionScore; }

    public Integer getChapId() { return chapId; }
    public void setChapId(Integer chapId) { this.chapId = chapId; }
}
