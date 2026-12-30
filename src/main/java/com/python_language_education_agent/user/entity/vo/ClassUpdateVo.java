package com.python_language_education_agent.user.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 更新班级请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassUpdateVo {
    /** 班级名称 */
    private String className;

    /** 年级 */
    private String grade;

    /** 班主任 */
    private String headTeacher;

    /** 描述 */
    private String description;
}
