package com.python_language_education_agent.course.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 创建/更新周子任务请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeekSubtaskSaveVo {
    /** 子任务类型：task_desc/code_impl/verify_test/writeup/reflection/submit_check */
    private String subtaskType;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 排序序号 */
    private Integer sortOrder;

    /** 是否必做：1必做 0选做 */
    private Integer required;
}
