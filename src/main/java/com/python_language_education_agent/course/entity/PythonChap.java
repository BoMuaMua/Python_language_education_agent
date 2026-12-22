package com.python_language_education_agent.course.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 语法章节表
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "python_chaps")
public class PythonChap {

    @Primary
    private Integer chapId;

    private String chapName;

    private Integer order;

    private String description;

    private String externalLink;
}
