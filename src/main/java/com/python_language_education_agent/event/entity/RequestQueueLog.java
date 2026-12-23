package com.python_language_education_agent.event.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 请求队列日志表（双队列调度记录）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "request_queue_log")
public class RequestQueueLog {

    @Primary
    private Integer reqId;

    /** 队列类型：student/teacher */
    private String queueType;

    /** 用户ID */
    private Integer userId;

    /** 请求类型 */
    private String requestType;

    /** 去重键 */
    private String dedupKey;

    /** 是否已处理：0=未处理，1=已处理 */
    private Integer processed;

    /** 等待时间（毫秒） */
    private Integer waitMs;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
