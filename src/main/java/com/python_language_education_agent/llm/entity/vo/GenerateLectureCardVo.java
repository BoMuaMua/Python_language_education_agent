package com.python_language_education_agent.llm.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 讲解卡生成请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerateLectureCardVo {
    /** 语法单元名称 */
    private String unitName;
}