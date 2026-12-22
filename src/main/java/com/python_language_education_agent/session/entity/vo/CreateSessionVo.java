package com.python_language_education_agent.session.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 创建学习会话请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionVo {
    /** 课程ID，可选 */
    private Integer courseId;

    /** 章节ID，可选 */
    private Integer chapId;
}