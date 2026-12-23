package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 链路启动请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChainStartVo {
    /** 任务描述(链路规划的任务内容) */
    private String taskDescription;
}
