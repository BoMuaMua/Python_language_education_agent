package com.python_language_education_agent.session.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话-单元进度表（FR-B-01: 单元解锁与学习进度追踪）
 * 记录某会话在某语法单元上的学习状态：是否已解锁、尝试次数、提示消耗、是否通过
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "session_unit_progress")
public class SessionUnitProgress {

    @Primary
    private Integer progressId;

    private Integer sessionId;

    private Integer userId;

    private Integer unitId;

    /** 状态：0=未开始 1=学习中 2=已通过 */
    private Integer status;

    /** 尝试次数 */
    private Integer attemptCount;

    /** 已消耗提示层级（kHintBudget 追踪） */
    private Integer hintUsed;

    /** 是否通过：0=否 1=是 */
    private Integer passed;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
