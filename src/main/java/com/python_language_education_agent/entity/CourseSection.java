package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 课程章节表(相当于章节表的二级列表)
public class CourseSection {
    private Integer sectionId;  // 课程章节ID
    private Integer courseId;  // 课程ID
    private String sectionName;  // 课程章节名称
    private Integer order;  // 课程章节顺序
    private String description;  // 小节讲解内容(可空)
}
