package com.python_language_education_agent.llm.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 对话请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatVo {
    /** 用户消息 */
    private String message;
}