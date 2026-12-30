package com.python_language_education_agent.course.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 批量保存周子任务请求参数（整体替换该周子任务）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeekSubtaskBatchVo {
    /** 子任务列表（按数组顺序作为 sortOrder） */
    private List<WeekSubtaskSaveVo> subtasks;
}
