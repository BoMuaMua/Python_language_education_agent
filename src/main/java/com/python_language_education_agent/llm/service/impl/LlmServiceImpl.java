package com.python_language_education_agent.llm.service.impl;

import com.python_language_education_agent.llm.service.LlmService;
import dev.langchain4j.model.chat.ChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * LLM 服务实现 (封装 LangChain4j ChatModel 调用)
 * 注意: 当前为骨架实现, 待 api-key 填入后替换为 AI Service 代理模式
 */
@Service
public class LlmServiceImpl implements LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmServiceImpl.class);

    private final ChatModel chatModel;

    @Autowired
    public LlmServiceImpl(@org.springframework.lang.Nullable ChatModel chatModel) {
        this.chatModel = chatModel;
        if (chatModel == null) {
            log.warn("LLM ChatModel 未初始化 (api-key 为空), LLM 功能不可用");
        } else {
            log.info("LLM ChatModel 已初始化");
        }
    }

    @Override
    public String chat(String userMessage) {
        log.info("LlmServiceImpl.chat 事件流: 进入, userMessage=" + userMessage);
        String result; // 事件流日志临时变量
        result = callLlm(userMessage);
        log.info("LlmServiceImpl.chat 事件流: 返回, 结果: " + result);
        return result;
    }

    @Override
    public String chatWithSystem(String systemPrompt, String userMessage) {
        log.info("LlmServiceImpl.chatWithSystem 事件流: 进入, systemPrompt=" + systemPrompt + ", userMessage=" + userMessage);
        String result; // 事件流日志临时变量
        String fullPrompt = systemPrompt + "\n\n用户: " + userMessage;
        result = callLlm(fullPrompt);
        log.info("LlmServiceImpl.chatWithSystem 事件流: 返回, 结果: " + result);
        return result;
    }

    @Override
    public String reviewCode(String code) {
        log.info("LlmServiceImpl.reviewCode 事件流: 进入, code=[已脱敏]");
        String result; // 事件流日志临时变量
        String prompt = "请审查以下Python代码, 指出错误并给出修改建议:\n```python\n" + code + "\n```";
        result = callLlm(prompt);
        log.info("LlmServiceImpl.reviewCode 事件流: 返回, 结果: " + result);
        return result;
    }

    @Override
    public String analyzeStudentData(String studentData) {
        log.info("LlmServiceImpl.analyzeStudentData 事件流: 进入, studentData=" + studentData);
        String result; // 事件流日志临时变量
        String prompt = "请分析以下学生答题数据, 给出学习风险评级和教学建议:\n" + studentData;
        result = callLlm(prompt);
        log.info("LlmServiceImpl.analyzeStudentData 事件流: 返回, 结果: " + result);
        return result;
    }

    @Override
    public String generateLectureCard(String unitName) {
        log.info("LlmServiceImpl.generateLectureCard 事件流: 进入, unitName=" + unitName);
        String result; // 事件流日志临时变量
        String prompt = "请为Python语法单元「" + unitName + "」生成讲解卡, 包含: 概念说明、代码示例、常见错误、练习题";
        result = callLlm(prompt);
        log.info("LlmServiceImpl.generateLectureCard 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 统一 LLM 调用入口
     */
    private String callLlm(String userMessage) {
        log.info("LlmServiceImpl.callLlm 事件流: 进入, userMessage=" + userMessage);
        String result; // 事件流日志临时变量
        if (chatModel == null) {
            result = "[LLM 未配置] 请在 application.yml 中填入 api-key 和 base-url";
            log.info("LlmServiceImpl.callLlm 事件流: 返回, 结果: " + result);
            return result;
        }
        try {
            result = chatModel.chat(userMessage);
            log.info("LlmServiceImpl.callLlm 事件流: 返回, 结果: " + result);
            return result;
        } catch (Exception e) {
            log.error("LLM 调用失败", e);
            result = "[LLM 调用失败] " + e.getMessage();
            log.info("LlmServiceImpl.callLlm 事件流: 返回, 结果: " + result);
            return result;
        }
    }
}