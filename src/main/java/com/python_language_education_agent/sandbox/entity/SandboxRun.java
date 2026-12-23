package com.python_language_education_agent.sandbox.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 代码运行记录表(沙箱执行: 代码/stdout/stderr/traceback, 映射语法单元, 供评估环使用)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sandbox_runs")
public class SandboxRun {

    @Primary
    private Integer runId;

    private Integer sessionId;

    private Integer userId;

    private Integer questionId;

    private Integer unitId;

    private String codeContent;

    private String stdout;

    private String stderr;

    private String traceback;

    private Integer status;

    private LocalDateTime runTime;
}
