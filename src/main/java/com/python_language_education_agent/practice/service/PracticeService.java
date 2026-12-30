package com.python_language_education_agent.practice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import com.python_language_education_agent.llm.service.LlmService;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 练习服务：出题 → 作答 → 判定 → 记录答题情境
 */
@Service
@Slf4j
public class PracticeService {

    /** 事件流日志临时变量: 编程题单测执行超时(秒) */
    private static final int JUDGE_TIMEOUT_SECONDS = 8;
    /** 事件流日志临时变量: 编程题单测 stdout 累积上限(字符) */
    private static final int JUDGE_STDOUT_MAX_CHARS = 2000;

    private final PracticeMapper practiceMapper;
    private final QuestionBankMapper questionMapper;
    private final AnsweringSituationMapper situationMapper;
    private final RedisUtil redisUtil;
    private final LlmService llmService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PracticeService(PracticeMapper practiceMapper, QuestionBankMapper questionMapper, AnsweringSituationMapper situationMapper, RedisUtil redisUtil, LlmService llmService) {
        this.practiceMapper = practiceMapper;
        this.questionMapper = questionMapper;
        this.situationMapper = situationMapper;
        this.redisUtil = redisUtil;
        this.llmService = llmService;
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
     * 更新练习（仅出题人或超管可改；已发布练习不允许改题目列表）
     */
    public Practice updatePractice(Integer practiceId, Practice patch, Integer currentUserId, Integer currentRole) {
        log.info("PracticeService.updatePractice 事件流: 进入, practiceId=" + practiceId + ", currentUserId=" + currentUserId);
        Practice result; // 事件流日志临时变量
        Practice existing = practiceMapper.findByPracticeId(practiceId);
        if (existing == null) {
            throw new BusinessException(404, "练习不存在");
        }
        boolean isOwner = currentUserId != null && currentUserId.equals(existing.getQuestionSetter());
        boolean isSuperAdmin = currentRole != null && currentRole == 3;
        if (!isOwner && !isSuperAdmin) {
            throw new BusinessException(403, "只能修改自己创建的练习");
        }
        if (existing.getStatus() != null && existing.getStatus() == 1
                && patch.getQuestionIds() != null && !patch.getQuestionIds().equals(existing.getQuestionIds())) {
            throw new BusinessException("已发布练习不允许修改题目列表");
        }
        if (patch.getPracticeName() != null && !patch.getPracticeName().isBlank()) {
            existing.setPracticeName(patch.getPracticeName());
        }
        if (patch.getCourseId() != null) {
            existing.setCourseId(patch.getCourseId());
        }
        if (patch.getPracticeDescription() != null) {
            existing.setPracticeDescription(patch.getPracticeDescription());
        }
        if (patch.getQuestionIds() != null && !patch.getQuestionIds().isBlank()) {
            existing.setQuestionIds(patch.getQuestionIds());
        }
        if (patch.getScore() != null) {
            existing.setScore(patch.getScore());
        }
        if (patch.getStatus() != null) {
            existing.setStatus(patch.getStatus());
        }
        if (patch.getDeadline() != null) {
            existing.setDeadline(patch.getDeadline());
        }
        practiceMapper.update(existing);
        // 写操作：废弃练习模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.PRACTICE_PREFIX);
        result = practiceMapper.findByPracticeId(practiceId);
        log.info("PracticeService.updatePractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除练习（仅出题人或超管可删；已发布练习不允许删除）
     */
    public void deletePractice(Integer practiceId, Integer currentUserId, Integer currentRole) {
        log.info("PracticeService.deletePractice 事件流: 进入, practiceId=" + practiceId + ", currentUserId=" + currentUserId);
        Practice existing = practiceMapper.findByPracticeId(practiceId);
        if (existing == null) {
            throw new BusinessException(404, "练习不存在");
        }
        boolean isOwner = currentUserId != null && currentUserId.equals(existing.getQuestionSetter());
        boolean isSuperAdmin = currentRole != null && currentRole == 3;
        if (!isOwner && !isSuperAdmin) {
            throw new BusinessException(403, "只能删除自己创建的练习");
        }
        if (existing.getStatus() != null && existing.getStatus() == 1) {
            throw new BusinessException("已发布练习不允许删除");
        }
        practiceMapper.delete(practiceId);
        // 写操作：废弃练习模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.PRACTICE_PREFIX);
        log.info("PracticeService.deletePractice 事件流: 返回, 结果: 已删除 practiceId=" + practiceId);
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
        Map<String, Object> judgeResult = judgeAnswer(question, answer);
        boolean correct = Boolean.TRUE.equals(judgeResult.get("isCorrect"));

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
        // 编程题判题明细: 每个测试用例的通过情况(非编程题为 null)
        if (judgeResult.get("testResults") != null) {
            result.put("testResults", judgeResult.get("testResults"));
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
     * <p>
     * 返回结构: isCorrect(是否正确), questionType(题目类型), judgeMode(判题方式),
     * testResults(编程题各测试用例通过情况, 非编程题为 null)
     *
     * @param question 题目
     * @param answer   学生答案
     * @return 判题结果
     */
    private Map<String, Object> judgeAnswer(QuestionBank question, String answer) {
        log.info("PracticeService.judgeAnswer 事件流: 进入, questionId=" + question.getQuestionId() + ", questionType=" + question.getQuestionType() + ", answer=[已脱敏]");
        Map<String, Object> result = new LinkedHashMap<>(); // 事件流日志临时变量
        result.put("questionType", question.getQuestionType());

        // 答案为空: 直接判错
        if (answer == null || answer.isBlank()) {
            result.put("isCorrect", false);
            result.put("judgeMode", "BLANK_ANSWER");
            log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
            return result;
        }

        // 编程题: 执行学生提交的代码, 按 tests 数组逐项比对 stdout
        // tests[].input 语义: stdin 测试数据(空串/"运行程序"=无输入); 表达式调用(如 f('x'))包装为 print 比对; shell 命令(含空格)走 shell 执行
        // 执行判题后再接入大模型语义判题: 执行判题未全对时, 由大模型判断代码功能是否正确(不强制依赖题库答案)
        if ("编程题".equals(question.getQuestionType())) {
            List<Map<String, Object>> tests = parseProgrammingTests(question.getQuestionAnswerJson());
            if (!tests.isEmpty()) {
                // 按 tests 数组判题, 全部通过才算正确
                List<Map<String, Object>> testResults = new ArrayList<>();
                int passed = 0;
                for (int i = 0; i < tests.size(); i++) {
                    Map<String, Object> testCase = tests.get(i);
                    Map<String, Object> testResult = judgeProgrammingTest(i + 1, answer, (String) testCase.get("input"), (String) testCase.get("expected_output"));
                    testResults.add(testResult);
                    if (Boolean.TRUE.equals(testResult.get("passed"))) {
                        passed++;
                    }
                }
                boolean execCorrect = passed == tests.size();
                // 执行判题未全对 → 大模型语义判题兜底(题库 tests 可能有数据质量问题, 不应强制依赖)
                if (!execCorrect) {
                    Boolean semanticCorrect = llmJudgeProgramming(question, answer);
                    if (semanticCorrect != null && semanticCorrect) {
                        result.put("isCorrect", true);
                        result.put("judgeMode", "LLM_SEMANTIC");
                        result.put("testResults", testResults);
                        log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
                        return result;
                    }
                }
                result.put("isCorrect", execCorrect);
                result.put("judgeMode", "PROGRAMMING_TESTS");
                result.put("testResults", testResults);
            } else {
                // questionAnswerJson 为空或解析失败: 大模型语义判题为主, 执行比对为辅
                Boolean semanticCorrect = llmJudgeProgramming(question, answer);
                if (semanticCorrect != null) {
                    result.put("isCorrect", semanticCorrect);
                    result.put("judgeMode", "LLM_SEMANTIC");
                } else {
                    String expected = question.getQuestionAnswer();
                    Map<String, Object> testResult = judgeProgrammingTest(1, answer, "", expected);
                    result.put("isCorrect", Boolean.TRUE.equals(testResult.get("passed")));
                    result.put("judgeMode", "FALLBACK_ANSWER");
                    result.put("testResults", List.of(testResult));
                }
            }
            log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
            return result;
        }

        // 非编程题: 保持原 equalsIgnoreCase 逻辑
        String expected = question.getQuestionAnswer();
        if (expected == null || expected.isBlank()) {
            result.put("isCorrect", false);
            result.put("judgeMode", "TEXT_COMPARE");
            log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
            return result;
        }
        // 忽略大小写与首尾空白比对
        result.put("isCorrect", expected.trim().equalsIgnoreCase(answer.trim()));
        result.put("judgeMode", "TEXT_COMPARE");
        log.info("PracticeService.judgeAnswer 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 大模型语义判题: 让大模型判断学生代码是否正确解答题目要求(不强制依赖题库参考答案)
     *
     * @return true=大模型判正确, false=大模型判错误, null=大模型不可用或回复无法解析(调用方回退执行判题)
     */
    private Boolean llmJudgeProgramming(QuestionBank question, String studentCode) {
        log.info("PracticeService.llmJudgeProgramming 事件流: 进入, questionId=" + question.getQuestionId());
        Boolean result; // 事件流日志临时变量
        try {
            String referenceCode = extractReferenceCode(question.getQuestionAnswerJson());
            String llmReply = llmService.judgeProgrammingSemantically(question.getQuestionContent(), studentCode, referenceCode);
            if (llmReply == null || llmReply.isBlank() || llmReply.startsWith("[LLM")) {
                result = null;
                log.info("PracticeService.llmJudgeProgramming 事件流: 返回, 结果: null(LLM不可用)");
                return result;
            }
            // 解析大模型返回的 JSON: {"correct":true/false,"reason":"..."}
            String cleaned = llmReply.trim();
            // 去掉可能的 markdown 代码块包裹
            if (cleaned.startsWith("```")) {
                int firstNl = cleaned.indexOf('\n');
                if (firstNl > 0) { cleaned = cleaned.substring(firstNl + 1); }
                int lastFence = cleaned.lastIndexOf("```");
                if (lastFence >= 0) { cleaned = cleaned.substring(0, lastFence); }
                cleaned = cleaned.trim();
            }
            JsonNode node = objectMapper.readTree(cleaned);
            if (node.has("correct")) {
                result = node.get("correct").asBoolean();
            } else {
                result = null;
            }
        } catch (Exception e) {
            log.error("PracticeService.llmJudgeProgramming 执行出错: " + e.getMessage(), e);
            result = null;
        }
        log.info("PracticeService.llmJudgeProgramming 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 从 questionAnswerJson 中提取 reference_code(可能为空或解析失败)
     */
    private String extractReferenceCode(String answerJson) {
        if (answerJson == null || answerJson.isBlank()) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(answerJson);
            JsonNode refNode = root.get("reference_code");
            return refNode != null && refNode.isTextual() ? refNode.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析编程题答案 JSON 的 tests 数组（格式: {"tests":[{"input":"代码","expected_output":"期望输出"}, ...]}）
     * 为空或解析失败返回空列表(由调用方回退到 questionAnswer 比对)
     */
    private List<Map<String, Object>> parseProgrammingTests(String answerJson) {
        log.info("PracticeService.parseProgrammingTests 事件流: 进入, answerJson=[已脱敏]");
        List<Map<String, Object>> result; // 事件流日志临时变量
        List<Map<String, Object>> tests = new ArrayList<>();
        if (answerJson == null || answerJson.isBlank()) {
            result = tests;
            log.info("PracticeService.parseProgrammingTests 事件流: 返回, 结果: 空(JSON为空, 调用方回退questionAnswer)");
            return result;
        }
        try {
            JsonNode root = objectMapper.readTree(answerJson);
            JsonNode testsNode = root.get("tests");
            if (testsNode != null && testsNode.isArray()) {
                for (JsonNode item : testsNode) {
                    String input = item.hasNonNull("input") ? item.get("input").asText() : null;
                    String expectedOutput = item.hasNonNull("expected_output") ? item.get("expected_output").asText() : null;
                    if (input != null) {
                        Map<String, Object> testCase = new LinkedHashMap<>();
                        testCase.put("input", input);
                        testCase.put("expected_output", expectedOutput);
                        tests.add(testCase);
                    }
                }
            }
        } catch (Exception e) {
            log.error("PracticeService.parseProgrammingTests 执行出错: " + e.getMessage(), e);
            tests = new ArrayList<>();
        }
        result = tests;
        log.info("PracticeService.parseProgrammingTests 事件流: 返回, 结果: 共" + result.size() + "个测试用例");
        return result;
    }

    /**
     * 执行单个编程题测试用例并比对输出（避免循环依赖, 不注入 SandboxService, 自行用 ProcessBuilder 执行）
     * 执行学生提交的代码, 将 tests[].input 作为 stdin 喂入(空串/"运行程序"=无输入),
     * 表达式调用(如 f('x'))包装为 print 追加到代码末尾, shell 命令(含空格)走 shell 执行;
     * 8 秒超时, stdout 截断 2000 字符, stdout.trim() 与 expected_output.trim() 比对
     *
     * @param caseNo         用例序号(1 起)
     * @param studentCode    学生答案代码
     * @param input          测试输入(stdin 数据或表达式调用)
     * @param expectedOutput 期望输出
     * @return 用例判题结果(passed/actual/expected/timeout)
     */
    private Map<String, Object> judgeProgrammingTest(int caseNo, String studentCode, String input, String expectedOutput) {
        log.info("PracticeService.judgeProgrammingTest 事件流: 进入, caseNo=" + caseNo + ", input=" + input);
        Map<String, Object> result = new LinkedHashMap<>(); // 事件流日志临时变量
        result.put("caseNo", caseNo);
        result.put("expected", expectedOutput);
        try {
            String trimmedInput = input == null ? "" : input.trim();
            // "运行程序"占位符或空串 = 无 stdin 输入
            boolean noInput = trimmedInput.isEmpty() || trimmedInput.startsWith("\u8fd0\u884c\u7a0b\u5e8f");
            // 表达式调用(如 check_identifier('var2')): 函数名(参数) 形式, 包装 print 比对返回值
            boolean isExprCall = !noInput && trimmedInput.matches("^[a-zA-Z_][a-zA-Z0-9_]*\\s*\\(.*\\)$");
            // shell 命令题(如 python3 --version): 仅明确以 shell 命令前缀开头的才走 shell, 避免把含空格的 stdin 数据误判
            boolean isShellCmd = !noInput && !isExprCall && trimmedInput.matches("^(python3?|sh|bash|chmod|cd|ls|cat|echo|mkdir|rm|cp|mv)\\s.*");
            // 其余(含空格的 stdin 数据/路径) 一律作为 stdin 喂给学生代码

            ProcessBuilder pb;
            String actualCode;
            if (isShellCmd) {
                // shell 命令题: 直接执行 shell 命令
                pb = new ProcessBuilder("sh", "-c", trimmedInput);
                actualCode = trimmedInput;
            } else {
                // Python 代码题: 学生代码 + (表达式调用时追加 print)
                StringBuilder codeBuilder = new StringBuilder(studentCode);
                if (isExprCall) {
                    codeBuilder.append("\nprint(").append(trimmedInput).append(")");
                }
                actualCode = codeBuilder.toString();
                pb = new ProcessBuilder("python3", "-c", actualCode);
            }
            Process process = pb.start();

            // 喂 stdin(非表达式/非shell时, input 作为 stdin 数据)
            if (!noInput && !isExprCall && !isShellCmd) {
                try (OutputStream os = process.getOutputStream()) {
                    os.write((trimmedInput + "\n").getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            } else {
                // 关闭 stdin, 避免 input() 阻塞
                process.getOutputStream().close();
            }

            StringBuilder stdout = new StringBuilder();
            boolean truncated = false; // 事件流日志临时变量
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // 达到上限后停止累积但继续读干流, 避免进程写管道阻塞
                    if (stdout.length() < JUDGE_STDOUT_MAX_CHARS) {
                        stdout.append(line).append("\n");
                        if (stdout.length() > JUDGE_STDOUT_MAX_CHARS) {
                            truncated = true;
                        }
                    } else {
                        truncated = true;
                    }
                }
            }

            boolean finished = process.waitFor(JUDGE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                result.put("passed", false);
                result.put("timeout", true);
                result.put("actual", "执行超时(超过" + JUDGE_TIMEOUT_SECONDS + "秒)");
            } else {
                String actual = stdout.toString() + (truncated ? "\n...[输出已截断]" : "");
                result.put("passed", expectedOutput != null && expectedOutput.trim().equals(actual.trim()));
                result.put("timeout", false);
                result.put("actual", actual);
            }
        } catch (Exception e) {
            log.error("PracticeService.judgeProgrammingTest 执行出错: " + e.getMessage(), e);
            result.put("passed", false);
            result.put("timeout", false);
            result.put("actual", "执行异常: " + e.getMessage());
        }
        log.info("PracticeService.judgeProgrammingTest 事件流: 返回, 结果: " + result);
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
