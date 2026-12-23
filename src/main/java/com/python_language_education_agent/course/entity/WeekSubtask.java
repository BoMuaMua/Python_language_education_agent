package com.python_language_education_agent.course.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 周子任务实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "week_subtask")
public class WeekSubtask {

    @Primary
    private Integer subtaskId;

    private Integer planId;

    private String subtaskType;

    private String title;

    private String content;

    private Integer sortOrder;

    private Integer required;

    private LocalDateTime createTime;
}
