package com.python_language_education_agent.course.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 课程分配请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseAssignVo {
    /** 教师用户ID */
    private Integer teacherId;

    /** 课程章节ID */
    private Integer sectionId;
}
