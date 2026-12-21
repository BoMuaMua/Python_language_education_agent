package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

import java.time.LocalDateTime;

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

    // ===== getter/setter =====

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }

    public Integer getChapId() { return chapId; }
    public void setChapId(Integer chapId) { this.chapId = chapId; }

    public Integer getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(Integer currentLevel) { this.currentLevel = currentLevel; }

    public Integer getFailCount() { return failCount; }
    public void setFailCount(Integer failCount) { this.failCount = failCount; }

    public Integer getHelpCount() { return helpCount; }
    public void setHelpCount(Integer helpCount) { this.helpCount = helpCount; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getLastActiveTime() { return lastActiveTime; }
    public void setLastActiveTime(LocalDateTime lastActiveTime) { this.lastActiveTime = lastActiveTime; }
}
