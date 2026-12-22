package com.python_language_education_agent.session.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "learning_sessions")
public class LearningSession {

    @Primary
    private String sessionId;        // 会话号(UUID, 与Eventlog.sessionId一致)

    private Integer userId;          // 学生用户ID

    private Integer courseId;        // 所属课程ID(可空)

    private Integer chapId;          // 当前章节ID(可空)

    private Integer currentLevel;    // 当前上下文披露等级(1-4)

    private Integer failCount;       // 连续失败次数

    private Integer helpCount;       // 求助次数

    private Integer status;          // 状态(0:进行中, 1:已完成)

    private LocalDateTime startTime; // 开始时间

    private LocalDateTime lastActiveTime; // 最近活跃时间
}
