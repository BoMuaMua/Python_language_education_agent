package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
// 练习表
public class Practice {
    private Integer practiceId;  // 练习ID
    private Integer chapId;  // 章节ID
    private Integer courseId;  // 所属课程ID
    private String practiceName;  // 练习名称
    private String practiceDescription;  // 练习描述
    private String questionIds;  // 练习题目ID列表(JSON格式)
    private Integer score;  // 练习分数
    private Integer status;  // 练习状态(0:未发布,1:已发布)
    private Integer questionSetter; // 练习出题人
    private LocalDateTime deadline;  // 作业截止时间(可空)
}
