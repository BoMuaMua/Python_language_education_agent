package com.python_language_education_agent.course.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 周子任务提交记录实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "week_submission")
public class WeekSubmission {

    @Primary
    private Integer submissionId;

    private Integer userId;

    private Integer weekNo;

    private Integer subtaskId;

    private String content;

    private Integer verified;

    private String verifyMsg;

    private LocalDateTime submittedAt;
}
