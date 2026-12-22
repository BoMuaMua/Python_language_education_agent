package com.python_language_education_agent.llm.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.llm.entity.vo.ChatVo;
import com.python_language_education_agent.llm.entity.vo.ChatWithSystemVo;
import com.python_language_education_agent.llm.entity.vo.ReviewCodeVo;
import com.python_language_education_agent.llm.entity.vo.AnalyzeStudentVo;
import com.python_language_education_agent.llm.entity.vo.GenerateLectureCardVo;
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
@Slf4j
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
        log.info("LlmController.health 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量
        result = Map.of(
                "status", "ok",
                "service", "llm",
                "message", "LLM 服务已加载 (api-key 未填入时调用会返回提示)"
        );
        log.info("LlmController.health 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 通用对话
     */
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody ChatVo vo) {
        log.info("LlmController.chat 事件流: 进入, vo=" + vo);
        Map<String, String> result; // 事件流日志临时变量
        String userMessage = vo.getMessage() != null ? vo.getMessage() : "";
        String reply = llmService.chat(userMessage);
        result = Map.of("reply", reply);
        log.info("LlmController.chat 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 带系统提示的对话
     */
    @PostMapping("/chat-with-system")
    public Map<String, String> chatWithSystem(@RequestBody ChatWithSystemVo vo) {
        log.info("LlmController.chatWithSystem 事件流: 进入, vo=" + vo);
        Map<String, String> result; // 事件流日志临时变量
        String systemPrompt = vo.getSystemPrompt() != null ? vo.getSystemPrompt() : "";
        String userMessage = vo.getMessage() != null ? vo.getMessage() : "";
        String reply = llmService.chatWithSystem(systemPrompt, userMessage);
        result = Map.of("reply", reply);
        log.info("LlmController.chatWithSystem 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 代码审查
     */
    @PostMapping("/review-code")
    public Map<String, String> reviewCode(@RequestBody ReviewCodeVo vo) {
        log.info("LlmController.reviewCode 事件流: 进入, vo=" + vo);
        Map<String, String> result; // 事件流日志临时变量
        String code = vo.getCode() != null ? vo.getCode() : "";
        String review = llmService.reviewCode(code);
        result = Map.of("review", review);
        log.info("LlmController.reviewCode 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 学情分析
     */
    @PostMapping("/analyze-student")
    public Map<String, String> analyzeStudent(@RequestBody AnalyzeStudentVo vo) {
        log.info("LlmController.analyzeStudent 事件流: 进入, vo=" + vo);
        Map<String, String> result; // 事件流日志临时变量
        String studentData = vo.getStudentData() != null ? vo.getStudentData() : "";
        String analysis = llmService.analyzeStudentData(studentData);
        result = Map.of("analysis", analysis);
        log.info("LlmController.analyzeStudent 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 讲解卡生成
     */
    @PostMapping("/generate-lecture-card")
    public Map<String, String> generateLectureCard(@RequestBody GenerateLectureCardVo vo) {
        log.info("LlmController.generateLectureCard 事件流: 进入, vo=" + vo);
        Map<String, String> result; // 事件流日志临时变量
        String unitName = vo.getUnitName() != null ? vo.getUnitName() : "";
        String card = llmService.generateLectureCard(unitName);
        result = Map.of("lectureCard", card);
        log.info("LlmController.generateLectureCard 事件流: 返回, 结果: " + result);
        return result;
    }
}