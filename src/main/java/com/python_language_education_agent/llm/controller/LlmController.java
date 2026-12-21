package com.python_language_education_agent.llm.controller;

import com.python_language_education_agent.llm.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * LLM 接口控制器
 * 提供对话、代码审查、学情分析、讲解卡生成等 REST 接口
 */
@RestController
@RequestMapping("/api/llm")
public class LlmController {

    private final LlmService llmService;

    @Autowired
    public LlmController(LlmService llmService) {
        this.llmService = llmService;
    }

    /**
     * 健康检查: 确认 LLM 服务是否可用
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "ok",
                "service", "llm",
                "message", "LLM 服务已加载 (api-key 未填入时调用会返回提示)"
        );
    }

    /**
     * 通用对话
     */
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.getOrDefault("message", "");
        String reply = llmService.chat(userMessage);
        return Map.of("reply", reply);
    }

    /**
     * 带系统提示的对话
     */
    @PostMapping("/chat-with-system")
    public Map<String, String> chatWithSystem(@RequestBody Map<String, String> request) {
        String systemPrompt = request.getOrDefault("systemPrompt", "");
        String userMessage = request.getOrDefault("message", "");
        String reply = llmService.chatWithSystem(systemPrompt, userMessage);
        return Map.of("reply", reply);
    }

    /**
     * 代码审查
     */
    @PostMapping("/review-code")
    public Map<String, String> reviewCode(@RequestBody Map<String, String> request) {
        String code = request.getOrDefault("code", "");
        String review = llmService.reviewCode(code);
        return Map.of("review", review);
    }

    /**
     * 学情分析
     */
    @PostMapping("/analyze-student")
    public Map<String, String> analyzeStudent(@RequestBody Map<String, String> request) {
        String studentData = request.getOrDefault("studentData", "");
        String analysis = llmService.analyzeStudentData(studentData);
        return Map.of("analysis", analysis);
    }

    /**
     * 讲解卡生成
     */
    @PostMapping("/generate-lecture-card")
    public Map<String, String> generateLectureCard(@RequestBody Map<String, String> request) {
        String unitName = request.getOrDefault("unitName", "");
        String card = llmService.generateLectureCard(unitName);
        return Map.of("lectureCard", card);
    }
}