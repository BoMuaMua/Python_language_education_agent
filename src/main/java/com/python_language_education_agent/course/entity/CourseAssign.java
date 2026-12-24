package com.python_language_education_agent.course.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 课程分配表(超管:教师↔课程章节)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "course_assigns")
public class CourseAssign {

    @Primary
    private Integer assignId;

    private Integer teacherId;

    private Integer sectionId;

    private LocalDateTime createTime;
}
