package com.python_language_education_agent.llm.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 带系统提示的对话请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatWithSystemVo {
    /** 系统提示词 */
    private String systemPrompt;

    /** 用户消息 */
    private String message;
}