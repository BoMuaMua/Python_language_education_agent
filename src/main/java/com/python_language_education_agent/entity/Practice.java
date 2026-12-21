package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

import java.time.LocalDateTime;

// 练习表
@Table(name = "practices")
public class Practice {

    @Primary
    private Integer practiceId;

    private Integer chapId;

    private Integer courseId;

    private String practiceName;

    private String practiceDescription;

    private String questionIds;

    private Integer score;

    private Integer status;

    private Integer questionSetter;

    private LocalDateTime deadline;

    public Integer getPracticeId() { return practiceId; }
    public void setPracticeId(Integer practiceId) { this.practiceId = practiceId; }

    public Integer getChapId() { return chapId; }
    public void setChapId(Integer chapId) { this.chapId = chapId; }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }

    public String getPracticeName() { return practiceName; }
    public void setPracticeName(String practiceName) { this.practiceName = practiceName; }

    public String getPracticeDescription() { return practiceDescription; }
    public void setPracticeDescription(String practiceDescription) { this.practiceDescription = practiceDescription; }

    public String getQuestionIds() { return questionIds; }
    public void setQuestionIds(String questionIds) { this.questionIds = questionIds; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Integer getQuestionSetter() { return questionSetter; }
    public void setQuestionSetter(Integer questionSetter) { this.questionSetter = questionSetter; }

    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
}
