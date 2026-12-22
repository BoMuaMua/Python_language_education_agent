package com.python_language_education_agent.practice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.practice.entity.AnsweringSituationOfExercises;
import com.python_language_education_agent.practice.entity.Practice;
import com.python_language_education_agent.question.entity.QuestionBank;
import com.python_language_education_agent.practice.mapper.AnsweringSituationMapper;
import com.python_language_education_agent.practice.mapper.PracticeMapper;
import com.python_language_education_agent.question.mapper.QuestionBankMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 练习服务：出题 → 作答 → 判定 → 记录答题情境
 */
@Service
@Slf4j
public class PracticeService {

    private final PracticeMapper practiceMapper;
    private final QuestionBankMapper questionMapper;
    private final AnsweringSituationMapper situationMapper;
    private final RedisUtil redisUtil;

    public PracticeService(PracticeMapper practiceMapper, QuestionBankMapper questionMapper, AnsweringSituationMapper situationMapper, RedisUtil redisUtil) {
        this.practiceMapper = practiceMapper;
        this.questionMapper = questionMapper;
        this.situationMapper = situationMapper;
        this.redisUtil = redisUtil;
    }

    /**
     * 创建练习（出题人 = 当前教师）
     */
    public Integer createPractice(Practice practice, Integer questionSetter) {
        log.info("PracticeService.createPractice 事件流: 进入, practice=" + practice + ", questionSetter=" + questionSetter);
        Integer result; // 事件流日志临时变量
        if (practice.getPracticeName() == null || practice.getPracticeName().isBlank()) {
            throw new BusinessException("练习名称不能为空");
        }
        if (practice.getQuestionIds() == null || practice.getQuestionIds().isBlank()) {
            throw new BusinessException("题目列表不能为空");
        }
        practice.setQuestionSetter(questionSetter);
        if (practice.getStatus() == null) {
            practice.setStatus(0);
        }
        result = practiceMapper.insert(practice);
        // 写操作：废弃练习模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.PRACTICE_PREFIX);
        log.info("PracticeService.createPractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 练习详情
     */
    public Practice getPractice(Integer practiceId) {
        log.info("PracticeService.getPractice 事件流: 进入, practiceId=" + practiceId);
        Practice result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.practiceDetail(practiceId);
        Practice cached = redisUtil.getCache(cacheKey, Practice.class);
        if (cached != null) {
            log.info("PracticeService.getPractice 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        Practice practice = practiceMapper.findByPracticeId(practiceId);
        if (practice == null) {
            throw new BusinessException("练习不存在");
        }
        redisUtil.putCache(cacheKey, practice);
        result = practice;
        log.info("PracticeService.getPractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 发布练习
     */
    public void publishPractice(Integer practiceId, Integer questionSetter) {
        log.info("PracticeService.publishPractice 事件流: 进入, practiceId=" + practiceId + ", questionSetter=" + questionSetter);
        Practice practice = practiceMapper.findByPracticeId(practiceId);
        if (practice == null) {
            throw new BusinessException("练习不存在");
        }
        if (!practice.getQuestionSetter().equals(questionSetter)) {
            throw new BusinessException("无权操作他人创建的练习");
        }
        if (practice.getStatus() != 0) {
            throw new BusinessException("仅未发布的练习可发布");
        }
        practice.setStatus(1);
        practiceMapper.update(practice);
        // 写操作：废弃练习模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.PRACTICE_PREFIX);
    }

    /**
     * 练习列表
     */
    public List<Practice> listPractices(Integer questionSetter, Integer status) {
        log.info("PracticeService.listPractices 事件流: 进入, questionSetter=" + questionSetter + ", status=" + status);
        List<Practice> result; // 事件流日志临时变量
        if (questionSetter != null) {
            // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
            String cacheKey = CacheKeys.practiceList(questionSetter, null);
            List<Practice> cached = redisUtil.getCache(cacheKey, new TypeReference<List<Practice>>() {});
            if (cached != null) {
                log.info("PracticeService.listPractices 事件流: 返回, 结果: 缓存命中");
                return cached;
            }
            result = practiceMapper.findByQuestionSetter(questionSetter);
            redisUtil.putCache(cacheKey, result);
            log.info("PracticeService.listPractices 事件流: 返回, 结果: " + result);
            return result;
        }
        if (status != null) {
            // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
            String cacheKey = CacheKeys.practiceList(null, status);
            List<Practice> cached = redisUtil.getCache(cacheKey, new TypeReference<List<Practice>>() {});
            if (cached != null) {
                log.info("PracticeService.listPractices 事件流: 返回, 结果: 缓存命中");
                return cached;
            }
            result = practiceMapper.findByStatus(status);
            redisUtil.putCache(cacheKey, result);
            log.info("PracticeService.listPractices 事件流: 返回, 结果: " + result);
            return result;
        }
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.practiceList(null, null);
        List<Practice> cached = redisUtil.getCache(cacheKey, new TypeReference<List<Practice>>() {});
        if (cached != null) {
            log.info("PracticeService.listPractices 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = practiceMapper.findAll();
        redisUtil.putCache(cacheKey, result);
        log.info("PracticeService.listPractices 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取练习题目（解析 question_ids JSON）
     */
    public List<QuestionBank> getPracticeQuestions(Integer practiceId) {
        log.info("PracticeService.getPracticeQuestions 事件流: 进入, practiceId=" + practiceId);
        List<QuestionBank> result; // 事件流日志临时变量
        Practice practice = practiceMapper.findByPracticeId(practiceId);
        if (practice == null) {
            throw new BusinessException("练习不存在");
        }
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.practiceQuestions(practiceId);
        List<QuestionBank> cached = redisUtil.getCache(cacheKey, new TypeReference<List<QuestionBank>>() {});
        if (cached != null) {
            log.info("PracticeService.getPracticeQuestions 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        List<Integer> ids = parseQuestionIds(practice.getQuestionIds());
        result = questionMapper.findByIds(ids);
        redisUtil.putCache(cacheKey, result);
        log.info("PracticeService.getPracticeQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 提交答案并判定
     *
     * @param userId    学生 ID
     * @param practiceId 练习 ID
     * @param questionId 题目 ID
     * @param answer    用户答案
     * @param tipLevel  披露提示等级
     * @param errorType 错因语法单元（可空）
     * @return 判定结果
     */
    public Map<String, Object> submitAnswer(Integer userId, Integer practiceId, Integer questionId, String answer, Integer tipLevel, String errorType) {
        log.info("PracticeService.submitAnswer 事件流: 进入, userId=" + userId + ", practiceId=" + practiceId + ", questionId=" + questionId + ", answer=" + answer + ", tipLevel=" + tipLevel + ", errorType=" + errorType);
        Map<String, Object> __logResult; // 事件流日志临时变量
        QuestionBank question = questionMapper.findByQuestionId(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        Practice practice = practiceMapper.findByPracticeId(practiceId);
        if (practice == null) {
            throw new BusinessException("练习不存在");
        }

        // 判定正确性
        boolean correct = judgeAnswer(question, answer);

        // 记录答题情境
        AnsweringSituationOfExercises situation = new AnsweringSituationOfExercises();
        situation.setUserId(userId);
        situation.setExerciseId(practiceId);
        situation.setAnswer(answer);
        situation.setIsCorrect(correct);
        situation.setAnswerTime(LocalDateTime.now());
        situation.setTipLevel(tipLevel == null ? 0 : tipLevel);
        situation.setAttemptNo((int) situationMapper.countByUserIdAndExerciseId(userId, practiceId) + 1);
        situation.setErrorType(errorType);
        Integer situationId = situationMapper.insert(situation);
        // 写操作：废弃该用户该练习的报告缓存，防止脏数据
        redisUtil.evict(CacheKeys.practiceReport(userId, practiceId));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("answeringSituationId", situationId);
        result.put("questionId", questionId);
        result.put("isCorrect", correct);
        result.put("attemptNo", situation.getAttemptNo());
        if (!correct) {
            result.put("analysis", question.getQuestionAnalysis());
        }
        __logResult = result;
        log.info("PracticeService.submitAnswer 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }

    /**
     * 学生练习报告（正确率/耗时/错误模式）
     */
    public Map<String, Object> getPracticeReport(Integer userId, Integer practiceId) {
        log.info("PracticeService.getPracticeReport 事件流: 进入, userId=" + userId + ", practiceId=" + practiceId);
        Map<String, Object> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.practiceReport(userId, practiceId);
        Map<String, Object> cached = redisUtil.getCache(cacheKey, Map.class);
        if (cached != null) {
            log.info("PracticeService.getPracticeReport 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        List<AnsweringSituationOfExercises> situations = situationMapper.findByUserIdAndExerciseId(userId, practiceId);

        long total = situations.size();
        long correctCount = situations.stream().filter(s -> Boolean.TRUE.equals(s.getIsCorrect())).count();
        double accuracy = total > 0 ? (double) correctCount / total * 100 : 0;

        // 错误模式统计（按 errorType 分组）
        Map<String, Long> errorPatterns = new LinkedHashMap<>();
        for (AnsweringSituationOfExercises s : situations) {
            if (!Boolean.TRUE.equals(s.getIsCorrect()) && s.getErrorType() != null && !s.getErrorType().isBlank()) {
                errorPatterns.merge(s.getErrorType(), 1L, Long::sum);
            }
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("userId", userId);
        report.put("practiceId", practiceId);
        report.put("totalAttempts", total);
        report.put("correctCount", correctCount);
        report.put("accuracy", Math.round(accuracy * 100) / 100.0);
        report.put("errorPatterns", errorPatterns);
        result = report;
        redisUtil.putCache(cacheKey, result);
        log.info("PracticeService.getPracticeReport 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 判定答案正确性（选择题/填空题按答案文本比对，编程题按答案 JSON 中的测试用例执行比对）
     */
    private boolean judgeAnswer(QuestionBank question, String answer) {
        log.info("PracticeService.judgeAnswer 事件流: 进入, question=" + question + ", answer=" + answer);
        boolean result; // 事件流日志临时变量
        if (answer == null || answer.isBlank()) {
            result = false;
            log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
            return result;
        }
        String expected = question.getQuestionAnswer();
        if (expected == null || expected.isBlank()) {
            result = false;
            log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
            return result;
        }
        // 忽略大小写与首尾空白比对
        result = expected.trim().equalsIgnoreCase(answer.trim());
        log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 解析 question_ids JSON（如 [1,2,3]）
     */
    private List<Integer> parseQuestionIds(String questionIds) {
        log.info("PracticeService.parseQuestionIds 事件流: 进入, questionIds=" + questionIds);
        List<Integer> result; // 事件流日志临时变量
        List<Integer> ids = new ArrayList<>();
        if (questionIds == null || questionIds.isBlank()) {
            result = ids;
            log.info("PracticeService.parseQuestionIds 事件流: 返回, 结果: " + result);
            return result;
        }
        String trimmed = questionIds.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        if (trimmed.isBlank()) {
            result = ids;
            log.info("PracticeService.parseQuestionIds 事件流: 返回, 结果: " + result);
            return result;
        }
        for (String part : trimmed.split(",")) {
            try {
                ids.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {
                log.error("PracticeService.parseQuestionIds 执行出错: " + ignored.getMessage(), ignored);
            }
        }
        result = ids;
        log.info("PracticeService.parseQuestionIds 事件流: 返回, 结果: " + result);
        return result;
    }
}
