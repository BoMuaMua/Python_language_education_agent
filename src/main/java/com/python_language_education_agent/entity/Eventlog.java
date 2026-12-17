package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 事件记录表
public class Eventlog {
    private Integer eventId;  // 事件ID
    private Integer userId;  // 用户ID
    private String eventType;  // 事件类型(主链路五环节+业务事件,取值收敛为枚举)
    private String eventDescription;  // 事件描述
    private LocalDateTime eventTime;   // 事件发生时间
    private Integer timestamp;  // 事件时间戳
    private Integer agentRole;  // 主链路五环节标识(1:规划者,2:执行者,3:披露者,4:导师,5:评估者;0或空表示非主链路事件)
    private String sessionId;  // 学习会话号(串联一次学习过程的五环节事件流,供回放)
    private Integer practiceId;  // 关联练习ID(可空)
    private Integer questionId;  // 关联题目ID(可空)
}
