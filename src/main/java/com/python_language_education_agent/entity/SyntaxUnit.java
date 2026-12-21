package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

// 语法单元表(FR-B-01: >=8个语法单元, 每单元含讲解卡/微任务/自动验收用例)
@Table(name = "syntax_units")
public class SyntaxUnit {

    @Primary
    private Integer unitId;

    private String unitName;

    private String lectureCard;

    private String microTasks;

    private String testCases;

    private Integer orderIndex;

    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    public String getLectureCard() { return lectureCard; }
    public void setLectureCard(String lectureCard) { this.lectureCard = lectureCard; }

    public String getMicroTasks() { return microTasks; }
    public void setMicroTasks(String microTasks) { this.microTasks = microTasks; }

    public String getTestCases() { return testCases; }
    public void setTestCases(String testCases) { this.testCases = testCases; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
}
