package com.python_language_education_agent.sandbox.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 代码安全检查请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeCheckVo {
    /** 待检查的代码内容 */
    private String code;
}
