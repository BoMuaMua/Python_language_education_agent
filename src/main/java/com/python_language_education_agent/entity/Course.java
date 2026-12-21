package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

// 课程表(8周课程体系编排FR-E-01)
@Table(name = "courses")
public class Course {

    @Primary
    private Integer courseId;

    private String courseName;

    private Integer courseOrder;

    private String description;

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Integer getCourseOrder() { return courseOrder; }
    public void setCourseOrder(Integer courseOrder) { this.courseOrder = courseOrder; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
