package com.python_language_education_agent.question.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.question.entity.QuestionBank;
import com.python_language_education_agent.question.mapper.QuestionBankMapper;
import com.python_language_education_agent.llm.service.LlmService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库服务：题目 CRUD + 分级提示披露
 * <p>
 * 缓存策略：读接口 cache-aside（先查 Redis，未命中查 MySQL 后写入）；
 * 写接口操作 MySQL 成功后废弃题库模块前缀缓存，防止脏数据。
 */
@Service
@Slf4j
public class QuestionBankService {

    private final QuestionBankMapper mapper;
    private final RedisUtil redisUtil;
    private final LlmService llmService;

    public QuestionBankService(QuestionBankMapper mapper, RedisUtil redisUtil, LlmService llmService) {
        this.mapper = mapper;
        this.redisUtil = redisUtil;
        this.llmService = llmService;
    }

    /**
     * 创建题目
     */
    public Integer createQuestion(QuestionBank question) {
        log.info("QuestionBankService.createQuestion 事件流: 进入, question=" + question);
        Integer result; // 事件流日志临时变量
        if (question.getQuestionType() == null || question.getQuestionType().isBlank()) {
            throw new BusinessException("题目类型不能为空");
        }
        if (question.getQuestionContent() == null || question.getQuestionContent().isBlank()) {
            throw new BusinessException("题目内容不能为空");
        }
        if (question.getDifficulty() == null || question.getDifficulty() < 1 || question.getDifficulty() > 3) {
            throw new BusinessException("难度无效(1-3)");
        }
        result = mapper.insert(question);
        // 写操作：废弃题库模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.QUESTION_PREFIX);
        log.info("QuestionBankService.createQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 题目详情
     */
    public QuestionBank getQuestion(Integer questionId) {
        log.info("QuestionBankService.getQuestion 事件流: 进入, questionId=" + questionId);
        QuestionBank result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.questionDetail(questionId);
        QuestionBank cached = redisUtil.getCache(cacheKey, QuestionBank.class);
        if (cached != null) {
            log.info("QuestionBankService.getQuestion 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        QuestionBank question = mapper.findByQuestionId(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        redisUtil.putCache(cacheKey, question);
        result = question;
        log.info("QuestionBankService.getQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新题目
     */
    public void updateQuestion(QuestionBank question) {
        log.info("QuestionBankService.updateQuestion 事件流: 进入, question=" + question);
        if (question.getQuestionId() == null) {
            throw new BusinessException("题目 ID 无效");
        }
        if (mapper.findByQuestionId(question.getQuestionId()) == null) {
            throw new BusinessException("题目不存在");
        }
        mapper.update(question);
        // 写操作：废弃题库模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.QUESTION_PREFIX);
    }

    /**
     * 删除题目
     */
    public void deleteQuestion(Integer questionId) {
        log.info("QuestionBankService.deleteQuestion 事件流: 进入, questionId=" + questionId);
        if (mapper.findByQuestionId(questionId) == null) {
            throw new BusinessException("题目不存在");
        }
        mapper.delete(questionId);
        // 写操作：废弃题库模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.QUESTION_PREFIX);
    }

    /**
     * 题目列表（按难度/节筛选）
     */
    public List<QuestionBank> listQuestions(Integer sectionId, Integer difficulty) {
        log.info("QuestionBankService.listQuestions 事件流: 进入, sectionId=" + sectionId + ", difficulty=" + difficulty);
        List<QuestionBank> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        if (sectionId != null) {
            String cacheKey = CacheKeys.questionListBySection(sectionId);
            List<QuestionBank> cached = redisUtil.getCache(cacheKey, new TypeReference<List<QuestionBank>>() {});
            if (cached != null) {
                log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: 缓存命中");
                return cached;
            }
            result = mapper.findBySectionId(sectionId);
            redisUtil.putCache(cacheKey, result);
            log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: " + result);
            return result;
        }
        if (difficulty != null) {
            String cacheKey = CacheKeys.questionListByDifficulty(difficulty);
            List<QuestionBank> cached = redisUtil.getCache(cacheKey, new TypeReference<List<QuestionBank>>() {});
            if (cached != null) {
                log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: 缓存命中");
                return cached;
            }
            result = mapper.findByDifficulty(difficulty);
            redisUtil.putCache(cacheKey, result);
            log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: " + result);
            return result;
        }
        List<QuestionBank> cachedAll = redisUtil.getCache(CacheKeys.QUESTION_LIST_ALL, new TypeReference<List<QuestionBank>>() {});
        if (cachedAll != null) {
            log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: 缓存命中");
            return cachedAll;
        }
        result = mapper.findAll();
        redisUtil.putCache(CacheKeys.QUESTION_LIST_ALL, result);
        log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按 ID 列表查询题目
     */
    public List<QuestionBank> getQuestionsByIds(List<Integer> ids) {
        log.info("QuestionBankService.getQuestionsByIds 事件流: 进入, ids=" + ids);
        List<QuestionBank> result; // 事件流日志临时变量
        result = mapper.findByIds(ids);
        log.info("QuestionBankService.getQuestionsByIds 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 题目总数
     */
    public long countQuestions() {
        log.info("QuestionBankService.countQuestions 事件流: 进入");
        long result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        Long cached = redisUtil.getCache(CacheKeys.QUESTION_COUNT, Long.class);
        if (cached != null) {
            log.info("QuestionBankService.countQuestions 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = mapper.count();
        redisUtil.putCache(CacheKeys.QUESTION_COUNT, result);
        log.info("QuestionBankService.countQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 大模型渐进式引导提示: 把题目和引导等级喂给大模型, 生成不含答案的引导提示
     * 提示按 (questionId, tipLevel) 缓存, 避免重复调用大模型
     */
    public Map<String, Object> generateGuideTip(Integer questionId, Integer tipLevel) {
        log.info("QuestionBankService.generateGuideTip 事件流: 进入, questionId=" + questionId + ", tipLevel=" + tipLevel);
        Map<String, Object> __logResult; // 事件流日志临时变量
        if (tipLevel == null || tipLevel < 1 || tipLevel > 4) {
            throw new BusinessException("引导等级无效(1-4)");
        }
        // 先查 Redis 缓存
        String cacheKey = CacheKeys.questionGuideTip(questionId, tipLevel);
        Map<String, Object> cached = redisUtil.getCache(cacheKey, Map.class);
        if (cached != null) {
            log.info("QuestionBankService.generateGuideTip 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        QuestionBank question = mapper.findByQuestionId(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        // 调用大模型生成引导提示(不喂答案字段, 只喂题目和引导等级)
        String guide = llmService.generateGuideTip(
                question.getQuestionContent(),
                question.getQuestionOptions(),
                tipLevel
        );
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("questionId", questionId);
        result.put("tipLevel", tipLevel);
        result.put("guide", guide);
        redisUtil.putCache(cacheKey, result);
        __logResult = result;
        log.info("QuestionBankService.generateGuideTip 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }
}
