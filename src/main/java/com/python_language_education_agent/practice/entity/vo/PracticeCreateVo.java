package com.python_language_education_agent.practice.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 练习创建请求参数（VO 包装，避免实体直收）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PracticeCreateVo {
    /** 所属课程ID */
    private Integer courseId;

    /** 练习名称 */
    private String practiceName;

    /** 练习描述 */
    private String practiceDescription;

    /** 关联题目ID列表(JSON字符串) */
    private String questionIds;

    /** 分数 */
    private Integer score;

    /** 状态 */
    private Integer status;

    /** 出题人 */
    private Integer questionSetter;

    /** 截止时间 */
    private String deadline;
}
