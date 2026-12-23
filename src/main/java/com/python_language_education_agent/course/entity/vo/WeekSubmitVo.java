package com.python_language_education_agent.course.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 子任务提交请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeekSubmitVo {
    /** 子任务ID */
    private Integer subtaskId;
    /** 提交内容 */
    private String content;
}
