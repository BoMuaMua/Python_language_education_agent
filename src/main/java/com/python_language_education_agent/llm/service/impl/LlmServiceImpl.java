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
        return callLlm(userMessage);
    }

    @Override
    public String chatWithSystem(String systemPrompt, String userMessage) {
        String fullPrompt = systemPrompt + "\n\n用户: " + userMessage;
        return callLlm(fullPrompt);
    }

    @Override
    public String reviewCode(String code) {
        String prompt = "请审查以下Python代码, 指出错误并给出修改建议:\n```python\n" + code + "\n```";
        return callLlm(prompt);
    }

    @Override
    public String analyzeStudentData(String studentData) {
        String prompt = "请分析以下学生答题数据, 给出学习风险评级和教学建议:\n" + studentData;
        return callLlm(prompt);
    }

    @Override
    public String generateLectureCard(String unitName) {
        String prompt = "请为Python语法单元「" + unitName + "」生成讲解卡, 包含: 概念说明、代码示例、常见错误、练习题";
        return callLlm(prompt);
    }

    /**
     * 统一 LLM 调用入口
     */
    private String callLlm(String userMessage) {
        if (chatModel == null) {
            return "[LLM 未配置] 请在 application.yml 中填入 api-key 和 base-url";
        }
        try {
            return chatModel.chat(userMessage);
        } catch (Exception e) {
            log.error("LLM 调用失败", e);
            return "[LLM 调用失败] " + e.getMessage();
        }
    }
}