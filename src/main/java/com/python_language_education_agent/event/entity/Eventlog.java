package com.python_language_education_agent.event.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 事件记录表(核心共享库: 统一事件记录, 支持双环共享/回放/看板统计)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "event_logs")
public class Eventlog {

    @Primary
    private Integer eventId;

    private Integer sessionId;

    private Integer userId;

    private String eventType;

    private String payload;

    private String eventDescription;

    private LocalDateTime eventTime;

    private Integer agentRole;

    private String practiceId;

    private String questionId;

    private Integer timestamp;
}
