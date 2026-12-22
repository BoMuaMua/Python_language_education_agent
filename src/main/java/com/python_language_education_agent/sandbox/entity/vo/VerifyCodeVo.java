package com.python_language_education_agent.sandbox.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 微任务验收请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyCodeVo {
    /** 代码内容 */
    private String code;
}