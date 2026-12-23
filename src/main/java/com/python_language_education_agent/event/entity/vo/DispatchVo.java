package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务分发请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispatchVo {
    /** 任务类型 */
    private String taskType;
    /** 任务载荷 */
    private String payload;
}
