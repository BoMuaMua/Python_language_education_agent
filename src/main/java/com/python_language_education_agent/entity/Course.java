package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 课程表(8周课程体系编排FR-E-01)
public class Course {
    private Integer courseId;  // 课程ID
    private String courseName;  // 课程名称
    private Integer courseOrder;  // 课程顺序(8周编排)
    private String description;  // 课程描述(可空)
}
