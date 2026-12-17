package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 题库表
public class QuestionBank {
    private Integer questionId;  // 题目ID
    private String questionType;  // 题目类型(选择题/填空题/编程题)
    private String questionContent;  // 题目内容
    private String questionOptions;  // 题目选项(选择题)
    private String questionAnswer;  // 题目答案(纯文本,选择/填空)
    private String questionAnswerJson;  // 结构化答案(JSON,编程题多测试用例,可空)
    private String questionAnalysis;  // 题目解析
    private Integer difficulty;  // 难度(1:易,2:中,3:难)
    private String grammarUnit;  // 所属语法单元(变量/运算/分支/循环/函数/容器/字符串)
    private String tip1;  // 提示1
    private String tip2;  // 提示2
    private String tip3;  // 提示3
    private String tip4;  // 提示4
    private Integer suggestionScore;  // 建议题目分数
    private Integer chapId;  // 章节ID
}
