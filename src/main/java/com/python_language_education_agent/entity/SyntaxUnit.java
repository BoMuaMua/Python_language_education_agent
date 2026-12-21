package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 语法单元表(FR-B-01: >=8个语法单元, 每单元含讲解卡/微任务/自动验收用例)
public class SyntaxUnit {
    private Integer unitId;      // 语法单元ID
    private String unitName;     // 语法单元名称(变量/运算/分支/循环/函数/容器/字符串等)
    private Integer chapId;      // 关联章节ID(与PythonChap打通, 可空)
    private String lectureCard;  // 讲解卡内容(长文本)
    private String microTasks;   // 微任务(JSON数组)
    private String testCases;    // 自动验收用例(JSON数组)
    private Integer orderIndex;  // 展示顺序
}
