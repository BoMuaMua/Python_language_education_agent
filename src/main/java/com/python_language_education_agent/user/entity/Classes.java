package com.python_language_education_agent.user.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "classes")
public class Classes {

    @Primary
    private Integer classId;

    private String className;

    private String grade;

    private String headTeacher;

    private String description;

    private LocalDateTime createTime;
}
