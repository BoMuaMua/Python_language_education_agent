package com.python_language_education_agent.sandbox.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 语法单元创建/更新请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyntaxUnitSaveVo {
    /** 单元名称 */
    private String unitName;

    /** 讲解卡(JSON字符串) */
    private String lectureCard;

    /** 微任务(JSON字符串) */
    private String microTasks;

    /** 验收用例(JSON字符串) */
    private String testCases;

    /** 排序序号 */
    private Integer orderIndex;
}
