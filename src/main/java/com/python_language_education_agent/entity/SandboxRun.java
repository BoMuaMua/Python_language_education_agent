package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

import java.time.LocalDateTime;

// 代码运行记录表(沙箱执行: 代码/stdout/stderr/traceback, 映射语法单元, 供评估环使用)
@Table(name = "sandbox_runs")
public class SandboxRun {

    @Primary
    private Integer runId;

    private String sessionId;

    private Integer userId;

    private Integer questionId;

    private Integer unitId;

    private String codeContent;

    private String stdout;

    private String stderr;

    private String traceback;

    private Integer status;

    private LocalDateTime runTime;

    public Integer getRunId() { return runId; }
    public void setRunId(Integer runId) { this.runId = runId; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getQuestionId() { return questionId; }
    public void setQuestionId(Integer questionId) { this.questionId = questionId; }

    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public String getCodeContent() { return codeContent; }
    public void setCodeContent(String codeContent) { this.codeContent = codeContent; }

    public String getStdout() { return stdout; }
    public void setStdout(String stdout) { this.stdout = stdout; }

    public String getStderr() { return stderr; }
    public void setStderr(String stderr) { this.stderr = stderr; }

    public String getTraceback() { return traceback; }
    public void setTraceback(String traceback) { this.traceback = traceback; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getRunTime() { return runTime; }
    public void setRunTime(LocalDateTime runTime) { this.runTime = runTime; }
}
