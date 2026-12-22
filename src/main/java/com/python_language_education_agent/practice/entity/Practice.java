package com.python_language_education_agent.practice.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 练习表
@Data
@NoArgsConstructor
@AllArgsConstructor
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
}
