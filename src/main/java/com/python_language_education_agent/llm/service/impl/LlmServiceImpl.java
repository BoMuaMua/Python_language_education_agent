package com.python_language_education_agent.llm.service.impl;

import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import com.python_language_education_agent.llm.service.LlmService;
import dev.langchain4j.model.chat.ChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * LLM 服务实现 (封装 LangChain4j ChatModel 调用)
 * 注意: 当前为骨架实现, 待 api-key 填入后替换为 AI Service 代理模式
 */
@Service
public class LlmServiceImpl implements LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmServiceImpl.class);

    private final ChatModel chatModel;
    private final RedisUtil redisUtil;

    @Autowired
    public LlmServiceImpl(@org.springframework.lang.Nullable ChatModel chatModel, RedisUtil redisUtil) {
        this.chatModel = chatModel;
        this.redisUtil = redisUtil;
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
        // 先查 Redis 缓存，命中直接返回；未命中调用 LLM 后写入缓存（仅缓存成功回复，未配置/调用失败不缓存）
        String cacheKey = CacheKeys.llmCache(sha256Hex(userMessage));
        String cached = redisUtil.getCache(cacheKey, String.class);
        if (cached != null) {
            log.info("LlmServiceImpl.callLlm 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        try {
            result = chatModel.chat(userMessage);
            redisUtil.putCache(cacheKey, result);
            log.info("LlmServiceImpl.callLlm 事件流: 返回, 结果: " + result);
            return result;
        } catch (Exception e) {
            log.error("LLM 调用失败", e);
            result = "[LLM 调用失败] " + e.getMessage();
            log.info("LlmServiceImpl.callLlm 事件流: 返回, 结果: " + result);
            return result;
        }
    }

    /**
     * 计算字符串的 SHA-256 十六进制摘要（用于 LLM 回复缓存键）
     */
    private String sha256Hex(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            log.error("LlmServiceImpl.sha256Hex 执行出错: " + e.getMessage(), e);
            return String.valueOf(text.hashCode());
        }
    }

    @Override
    public String generateGuideTip(String questionContent, String questionOptions, Integer tipLevel) {
        log.info("LlmServiceImpl.generateGuideTip 事件流: 进入, questionContent=" + questionContent + ", tipLevel=" + tipLevel);
        String result; // 事件流日志临时变量
        int level = tipLevel == null ? 1 : Math.max(1, Math.min(4, tipLevel));
        String optionsPart = (questionOptions == null || questionOptions.isBlank()) ? "" : "\n选项:\n" + questionOptions;
        String prompt = "你是一名Python编程教学导师。学生正在做一道题目, 需要你给出渐进式引导提示帮助学生自己思考出答案。\n\n"
                + "题目:\n" + questionContent + optionsPart + "\n\n"
                + "引导等级: " + level + " (1=最委婉, 只点明考察方向; 4=最接近答案, 但仍不能直接说出正确选项或完整答案)\n\n"
                + "硬性要求:\n"
                + "1. 绝对不能直接给出正确答案、正确选项字母或完整正确代码;\n"
                + "2. 用启发式提问或关键点提示, 引导学生自己推理;\n"
                + "3. 引导等级越高, 提示越接近答案, 但依然守住第1条;\n"
                + "4. 回答简洁, 不超过80字, 不要用markdown格式。";
        result = callLlm(prompt);
        log.info("LlmServiceImpl.generateGuideTip 事件流: 返回, 结果: " + result);
        return result;
    }

    @Override
    public String judgeProgrammingSemantically(String questionContent, String studentCode, String referenceCode) {
        log.info("LlmServiceImpl.judgeProgrammingSemantically 事件流: 进入, questionContent=" + questionContent + ", studentCode=[已脱敏], referenceCode=[已脱敏]");
        String result; // 事件流日志临时变量
        String refPart = (referenceCode == null || referenceCode.isBlank()) ? "" : "\n【参考代码(仅补充参考, 学生代码不必与其一致)】:\n" + referenceCode;
        String prompt = "你是一名Python编程判题导师。请判断学生提交的代码是否正确解答题目要求。\n\n"
                + "【题目要求】:\n" + questionContent + "\n\n"
                + "【学生代码】:\n" + studentCode + refPart + "\n\n"
                + "判题规则:\n"
                + "1. 重点判断学生代码的功能是否正确(能否实现题目要求), 不要机械比对参考代码;\n"
                + "2. 学生代码与参考代码写法不同但功能正确, 应判正确;\n"
                + "3. 代码有语法错误、逻辑错误、或未实现题目要求, 判错误;\n"
                + "4. 只输出JSON, 格式: {\"correct\":true或false,\"reason\":\"一句话理由\"}, 不要输出其他内容。";
        result = callLlm(prompt);
        log.info("LlmServiceImpl.judgeProgrammingSemantically 事件流: 返回, 结果: " + result);
        return result;
    }

}