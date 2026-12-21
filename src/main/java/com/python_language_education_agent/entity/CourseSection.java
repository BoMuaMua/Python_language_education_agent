package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

// 课程章节表(相当于章节表的二级列表)
@Table(name = "course_sections")
public class CourseSection {

    @Primary
    private Integer sectionId;

    private Integer courseId;

    private String sectionName;

    private Integer order;

    private String description;

    public Integer getSectionId() { return sectionId; }
    public void setSectionId(Integer sectionId) { this.sectionId = sectionId; }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public Integer getOrder() { return order; }
    public void setOrder(Integer order) { this.order = order; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
