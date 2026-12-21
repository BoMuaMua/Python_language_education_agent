package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 事件记录表(核心共享库: 统一事件记录, 支持双环共享/回放/看板统计)
public class Eventlog {
    private Integer eventId;      // 事件ID
    private String sessionId;     // 学习会话号(串联一次学习过程的五环节事件流,供回放)
    private Integer userId;       // 用户ID
    private String eventType;     // 事件类型(主链路: PLAN/EXECUTE/REVEAL/TUTOR/EVALUATE; 教师干预: EVENT_STREAM/RISK_SCORE/INSIGHT/INTERVENTION_PLAN)
    private String payload;       // 事件载荷(JSONB, 存储事件详细数据)
    private LocalDateTime createdAt; // 创建时间
}