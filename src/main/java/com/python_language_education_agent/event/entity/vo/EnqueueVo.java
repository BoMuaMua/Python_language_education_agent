package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入队请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnqueueVo {
    /** 队列类型：student/teacher（后端根据用户角色自动决定，前端可不传） */
    private String queueType;
    /** 请求类型 */
    private String requestType;
    /** 请求载荷 */
    private String payload;
}
