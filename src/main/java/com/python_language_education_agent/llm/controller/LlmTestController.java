package com.python_language_education_agent.llm.controller;

import dev.langchain4j.model.chat.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * LLM 测试接口
 * 用一段最简单的提示词, 让用户通过接口直接与大模型对话
 * 使用前提: 在 application.yml 中填入 api-key 和 base-url
 */
@RestController
@RequestMapping("/api/test")
public class LlmTestController {

    private final ChatModel chatModel;

    @Autowired
    public LlmTestController(@Nullable ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 测试状态: 检查 LLM 是否已配置
     */
    @GetMapping("/status")
    public Map<String, Object> status() {
        boolean configured = chatModel != null;
        return Map.of(
                "configured", configured,
                "message", configured ? "LLM 已配置, 可以对话" : "LLM 未配置, 请在 application.yml 填入 api-key 和 base-url"
        );
    }

    /**
     * 对话测试接口
     * 请求体: {"message": "你好"}
     * 返回体: {"reply": "..."}
     */
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.getOrDefault("message", "");
        if (userMessage.isBlank()) {
            return Map.of("reply", "[错误] message 不能为空");
        }
        if (chatModel == null) {
            return Map.of("reply", "[LLM 未配置] 请在 application.yml 中填入 api-key 和 base-url, 然后重启服务");
        }
        try {
            String reply = chatModel.chat(userMessage);
            return Map.of("reply", reply);
        } catch (Exception e) {
            return Map.of("reply", "[LLM 调用失败] " + e.getMessage());
        }
    }
}