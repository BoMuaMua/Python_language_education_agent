package com.python_language_education_agent.course.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 创建/更新周计划请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeekPlanSaveVo {
    /** 周号（1-8，唯一） */
    private Integer weekNo;

    /** 周标题 */
    private String weekTitle;

    /** 周描述 */
    private String description;

    /** 排序序号 */
    private Integer orderIndex;
}
