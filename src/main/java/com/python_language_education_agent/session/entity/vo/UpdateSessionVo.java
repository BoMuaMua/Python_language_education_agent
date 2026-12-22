package com.python_language_education_agent.session.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 更新学习会话请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSessionVo {
    /** 课程ID，可选 */
    private Integer courseId;

    /** 章节ID，可选 */
    private Integer chapId;

    /** 当前披露等级，可选 */
    private Integer currentLevel;
}