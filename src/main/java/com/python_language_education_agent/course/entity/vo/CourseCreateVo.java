package com.python_language_education_agent.course.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 课程创建请求参数（VO 包装，避免实体直收）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseCreateVo {
    /** 所属课程ID */
    private Integer courseId;

    /** 章节名称 */
    private String sectionName;

    /** 排序号 */
    private Integer order;

    /** 描述 */
    private String description;

    /** Markdown 教学内容 */
    private String content;
}
