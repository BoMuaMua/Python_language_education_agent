package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 并行执行请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParallelVo {
    /** 任务类型列表 */
    private List<String> taskTypes;
    /** 任务载荷 */
    private String payload;
}
