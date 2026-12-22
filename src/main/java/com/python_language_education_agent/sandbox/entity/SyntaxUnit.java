package com.python_language_education_agent.sandbox.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 语法单元表(FR-B-01: >=8个语法单元, 每单元含讲解卡/微任务/自动验收用例)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "syntax_units")
public class SyntaxUnit {

    @Primary
    private Integer unitId;

    private String unitName;

    private String lectureCard;

    private String microTasks;

    private String testCases;

    private Integer orderIndex;
}
