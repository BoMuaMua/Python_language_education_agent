package com.python_language_education_agent.course.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 八周课程周计划表
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "course_week_plan")
public class CourseWeekPlan {

    @Primary
    private Integer planId;

    private Integer weekNo;

    private String weekTitle;

    private String description;

    private Integer orderIndex;

    private LocalDateTime createTime;
}
