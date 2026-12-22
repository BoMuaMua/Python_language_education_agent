package com.python_language_education_agent.course.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 课程章节表(相当于章节表的二级列表)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "course_sections")
public class CourseSection {

    @Primary
    private Integer sectionId;

    private Integer courseId;

    /** 所属语法章节 python_chaps.chap_id */
    private Integer chapId;

    private String sectionName;

    private Integer order;

    private String description;

    /** Markdown 教学内容 */
    private String content;
}
