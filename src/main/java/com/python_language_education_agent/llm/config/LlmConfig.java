package com.python_language_education_agent.llm.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * LLM 配置类
 * 从 AiConfigLoader (config/ai-config.json) 读取配置, 构建 ChatModel
 * 不再依赖 application.yml
 */
@Configuration
public class LlmConfig {

    private static final Logger log = LoggerFactory.getLogger(LlmConfig.class);

    private final AiConfigLoader aiConfigLoader;

    public LlmConfig(AiConfigLoader aiConfigLoader) {
        this.aiConfigLoader = aiConfigLoader;
    }

    @Bean
    public ChatModel chatModel() {
        log.info("LlmConfig.chatModel 事件流: 进入");
        ChatModel result; // 事件流日志临时变量
        AiConfig cfg = aiConfigLoader.getConfig();
        if (cfg == null || cfg.getApiKey() == null || cfg.getApiKey().isBlank()) {
            log.warn("AI 配置缺失或未设置 apiKey, ChatModel 不可用");
            result = null;
            log.info("LlmConfig.chatModel 事件流: 返回, 结果: " + result);
            return result;
        }

        log.info("初始化 ChatModel: provider={}, model={}, baseUrl={}",
                cfg.getProviderId(), cfg.getModelName(), cfg.getApiBaseUrl());

        result = OpenAiChatModel.builder()
                .apiKey(cfg.getApiKey())
                .baseUrl(cfg.getApiBaseUrl())
                .modelName(cfg.getModelName())
                .temperature(0.3)
                .timeout(Duration.ofSeconds(60))
                .build();
        log.info("LlmConfig.chatModel 事件流: 返回, 结果: " + result);
        return result;
    }
}