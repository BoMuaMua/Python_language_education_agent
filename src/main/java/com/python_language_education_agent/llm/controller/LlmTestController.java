package com.python_language_education_agent.llm.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.llm.entity.vo.ChatVo;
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
@Slf4j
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
        log.info("LlmTestController.status 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量
        boolean configured = chatModel != null;
        result = Map.of(
                "configured", configured,
                "message", configured ? "LLM 已配置, 可以对话" : "LLM 未配置, 请在 application.yml 填入 api-key 和 base-url"
        );
        log.info("LlmTestController.status 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 对话测试接口
     * 请求体: {"message": "你好"}
     * 返回体: {"reply": "..."}
     */
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody ChatVo vo) {
        log.info("LlmTestController.chat 事件流: 进入, vo=" + vo);
        Map<String, String> result; // 事件流日志临时变量
        String userMessage = vo.getMessage() != null ? vo.getMessage() : "";
        if (userMessage.isBlank()) {
            result = Map.of("reply", "[错误] message 不能为空");
            log.info("LlmTestController.chat 事件流: 返回, 结果: " + result);
            return result;
        }
        if (chatModel == null) {
            result = Map.of("reply", "[LLM 未配置] 请在 application.yml 中填入 api-key 和 base-url, 然后重启服务");
            log.info("LlmTestController.chat 事件流: 返回, 结果: " + result);
            return result;
        }
        try {
            String reply = chatModel.chat(userMessage);
            result = Map.of("reply", reply);
            log.info("LlmTestController.chat 事件流: 返回, 结果: " + result);
            return result;
        } catch (Exception e) {
            log.error("LlmTestController.chat 执行出错: " + e.getMessage(), e);
            result = Map.of("reply", "[LLM 调用失败] " + e.getMessage());
            log.info("LlmTestController.chat 事件流: 返回, 结果: " + result);
            return result;
        }
    }
}