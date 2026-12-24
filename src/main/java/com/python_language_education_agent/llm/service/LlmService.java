package com.python_language_education_agent.llm.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * 双环教育智能体 LLM 服务接口
 * LangChain4j AI Service 声明式接口, 框架自动代理实现
 */
public interface LlmService {

    /**
     * 通用对话 (内环-导师环节: 解答学生问题)
     */
    @SystemMessage("你是一个Python编程教学助手, 帮助学生理解语法概念、调试代码错误。回答要简洁、有代码示例。")
    String chat(@UserMessage String userMessage);

    /**
     * 带系统提示的对话 (可定制角色)
     */
    @SystemMessage("{{systemPrompt}}")
    String chatWithSystem(@V("systemPrompt") String systemPrompt, @UserMessage String userMessage);

    /**
     * 代码审查 (内环-评估环节: 审查学生提交的代码)
     */
    @SystemMessage("你是Python代码审查助手。学生提交的代码如下, 请指出错误并给出修改建议:\n```python\n{{code}}\n```")
    String reviewCode(@V("code") String code);

    /**
     * 学情分析 (外环-教师干预: 分析学生答题数据)
     */
    @SystemMessage("你是学情分析助手。根据以下学生答题记录, 分析学习风险并给出教学建议:\n{{studentData}}")
    String analyzeStudentData(@V("studentData") String studentData);

    /**
     * 讲解卡生成 (FR-B-01: 生成语法单元讲解内容)
     */
    @SystemMessage("你是Python教学专家。请为以下语法单元生成讲解卡内容, 包含: 概念说明、代码示例、常见错误、练习题:\n语法单元: {{unitName}}")
    String generateLectureCard(@V("unitName") String unitName);

    /**
     * 渐进式引导提示 (外环-学生答疑: 不直接给出正确答案, 只渐进式引导)
     * @param questionContent 题目内容
     * @param questionOptions 题目选项(可空)
     * @param tipLevel 引导等级(1-4), 等级越高引导越直接
     * @return 引导提示文本
     */
    String generateGuideTip(@V("questionContent") String questionContent,
                            @V("questionOptions") String questionOptions,
                            @V("tipLevel") Integer tipLevel);

    /**
     * 编程题语义判题 (大模型审查学生代码是否正确解答题意, 不强制依赖题库参考答案)
     * @param questionContent 题目内容
     * @param studentCode 学生提交的代码
     * @param referenceCode 题库参考代码(可空, 仅作补充参考)
     * @return 大模型返回的 JSON 字符串: {"correct":true/false,"reason":"..."}
     */
    String judgeProgrammingSemantically(@V("questionContent") String questionContent,
                                        @V("studentCode") String studentCode,
                                        @V("referenceCode") String referenceCode);
}
