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
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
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
    private final ObjectMapper objectMapper = new ObjectMapper();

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

        // 编程题: 解析 questionAnswerJson 的 tests 数组, 逐项用 python 执行 input 并比对 stdout
        if ("编程题".equals(question.getQuestionType())) {
            List<Map<String, Object>> tests = parseProgrammingTests(question.getQuestionAnswerJson());
            if (!tests.isEmpty()) {
                // 按 tests 数组判题, 全部通过才算正确
                List<Map<String, Object>> testResults = new ArrayList<>();
                int passed = 0;
                for (int i = 0; i < tests.size(); i++) {
                    Map<String, Object> testCase = tests.get(i);
                    Map<String, Object> testResult = judgeProgrammingTest(i + 1, (String) testCase.get("input"), (String) testCase.get("expected_output"));
                    testResults.add(testResult);
                    if (Boolean.TRUE.equals(testResult.get("passed"))) {
                        passed++;
                    }
                }
                result.put("isCorrect", passed == tests.size());
                result.put("judgeMode", "PROGRAMMING_TESTS");
                result.put("testResults", testResults);
            } else {
                // questionAnswerJson 为空或解析失败: 回退到用 questionAnswer 作为唯一期望输出执行比对
                String expected = question.getQuestionAnswer();
                Map<String, Object> testResult = judgeProgrammingTest(1, answer, expected);
                result.put("isCorrect", Boolean.TRUE.equals(testResult.get("passed")));
                result.put("judgeMode", "FALLBACK_ANSWER");
                result.put("testResults", List.of(testResult));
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
     * python -c input 执行, 8 秒超时, stdout 截断 2000 字符, stdout.trim() 与 expected_output.trim() 比对
     *
     * @param caseNo         用例序号(1 起)
     * @param studentCode    学生答案代码
     * @param expectedOutput 期望输出
     * @return 用例判题结果(passed/actual/expected/timeout)
     */
    private Map<String, Object> judgeProgrammingTest(int caseNo, String studentCode, String expectedOutput) {
        log.info("PracticeService.judgeProgrammingTest 事件流: 进入, caseNo=" + caseNo);
        Map<String, Object> result = new LinkedHashMap<>(); // 事件流日志临时变量
        result.put("caseNo", caseNo);
        result.put("expected", expectedOutput);
        try {
            ProcessBuilder pb = new ProcessBuilder("python", "-c", studentCode);
            Process process = pb.start();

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
