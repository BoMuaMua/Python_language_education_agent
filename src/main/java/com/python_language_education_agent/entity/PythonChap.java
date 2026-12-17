package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PythonChap {
    private Integer chapId;  // 章节ID
    private String chapName;  // 章节名称
    private Integer order;  // 章节顺序
    private String description;  // 讲解卡内容(语法学习单元讲解)
    private String externalLink;  // 章节外部链接
}
