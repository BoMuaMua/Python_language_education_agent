package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
// 代码运行记录表(沙箱执行: 代码/stdout/stderr/traceback, 映射语法单元, 供评估环使用)
public class SandboxRun {
    private Integer runId;         // 运行记录ID
    private String sessionId;      // 学习会话号(与Eventlog.sessionId一致)
    private Integer userId;        // 学生用户ID
    private Integer questionId;    // 关联题目ID(编程题, 可空)
    private Integer unitId;        // 映射语法单元ID(可空)
    private String codeContent;    // 提交的代码内容
    private String stdout;         // 标准输出
    private String stderr;         // 标准错误
    private String traceback;      // 异常回溯
    private Integer status;        // 运行状态(0:待运行, 1:成功, 2:失败, 3:超时)
    private LocalDateTime runTime; // 运行时间
}
