package com.python_language_education_agent.event.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 链路步骤记录请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChainStepVo {
    /** 链路标识(recordId, 即链路启动返回的 eventId) */
    private Integer recordId;

    /** 步骤类型: PLAN/EXECUTE/REVEAL/TUTOR/EVALUATE 之一 */
    private String stepType;

    /** 步骤载荷(JSON 字符串) */
    private String payload;

    /** 步骤描述 */
    private String description;
}
