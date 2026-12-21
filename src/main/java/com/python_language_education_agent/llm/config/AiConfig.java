package com.python_language_education_agent.llm.config;

import lombok.Data;

/**
 * AI 模型配置 (对应 config/ai-config.json)
 * 字段简化为: providerId / displayName / apiBaseUrl / apiProtocol / apiKey / modelName
 */
@Data
public class AiConfig {
    private String providerId;   // 供应商标识
    private String displayName;  // 显示名称
    private String apiBaseUrl;   // API 地址
    private String apiProtocol;  // API 协议 (openai-chat-completions)
    private String apiKey;       // API 密钥
    private String modelName;    // 模型名称
}