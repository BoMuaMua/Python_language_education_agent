package com.python_language_education_agent.event.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 事件记录请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordEventVo {
    /** 学习会话ID */
    private String sessionId;

    /** 事件类型 */
    private String eventType;

    /** 事件载荷 */
    private String payload;

    /** 事件描述 */
    private String description;

    /** 环节标识：数字编码或枚举名称，可选 */
    private Object agentRole;
}