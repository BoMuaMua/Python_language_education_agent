package com.python_language_education_agent.sandbox.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 工具拦截日志表（沙箱安全：记录代码越权调用拦截事件）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tool_intercept_log")
public class ToolInterceptLog {

    @Primary
    private Integer logId;

    /** 用户ID */
    private Integer userId;

    /** 违规工具/模块名称 */
    private String toolName;

    /** 动作类型: network_read / file_write / file_read / process_spawn / import_exec */
    private String action;

    /** 是否拦截: 1=拦截, 0=放行 */
    private Integer intercepted;

    /** 拦截原因描述 */
    private String reason;

    /** 代码哈希(SHA-256, 用于去重/审计) */
    private String codeHash;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
