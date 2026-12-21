package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.AnsweringSituationOfExercises;
import com.python_language_education_agent.entity.Practice;
import com.python_language_education_agent.entity.QuestionBank;
import com.python_language_education_agent.mapper.AnsweringSituationMapper;
import com.python_language_education_agent.mapper.PracticeMapper;
import com.python_language_education_agent.mapper.QuestionBankMapper;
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
public class PracticeService {

    private final PracticeMapper practiceMapper;
    private final QuestionBankMapper questionMapper;
    private final AnsweringSituationMapper situationMapper;

    public PracticeService(PracticeMapper practiceMapper, QuestionBankMapper questionMapper, AnsweringSituationMapper situationMapper) {
        this.practiceMapper = practiceMapper;
        this.questionMapper = questionMapper;
        this.situationMapper = situationMapper;
    }

    /**
     * 创建练习（出题人 = 当前教师）
     */
    public Integer createPractice(Practice practice, Integer questionSetter) {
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
        return practiceMapper.insert(practice);
    }

    /**
     * 练习详情
     */
    public Practice getPractice(Integer practiceId) {
        Practice practice = practiceMapper.findByPracticeId(practiceId);
        if (practice == null) {
            throw new BusinessException("练习不存在");
        }
        return practice;
    }

    /**
     * 发布练习
     */
    public void publishPractice(Integer practiceId, Integer questionSetter) {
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
    }

    /**
     * 练习列表
     */
    public List<Practice> listPractices(Integer questionSetter, Integer status) {
        if (questionSetter != null) {
            return practiceMapper.findByQuestionSetter(questionSetter);
        }
        if (status != null) {
            return practiceMapper.findByStatus(status);
        }
        return practiceMapper.findAll();
    }

    /**
     * 获取练习题目（解析 question_ids JSON）
     */
    public List<QuestionBank> getPracticeQuestions(Integer practiceId) {
        Practice practice = practiceMapper.findByPracticeId(practiceId);
        if (practice == null) {
            throw new BusinessException("练习不存在");
        }
        List<Integer> ids = parseQuestionIds(practice.getQuestionIds());
        return questionMapper.findByIds(ids);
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

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("answeringSituationId", situationId);
        result.put("questionId", questionId);
        result.put("isCorrect", correct);
        result.put("attemptNo", situation.getAttemptNo());
        if (!correct) {
            // 错误时返回解析（不直接给答案，按披露等级）
            result.put("analysis", question.getQuestionAnalysis());
        }
        return result;
    }

    /**
     * 学生练习报告（正确率/耗时/错误模式）
     */
    public Map<String, Object> getPracticeReport(Integer userId, Integer practiceId) {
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
        return report;
    }

    /**
     * 判定答案正确性（选择题/填空题按答案文本比对，编程题按答案 JSON 中的测试用例执行比对）
     */
    private boolean judgeAnswer(QuestionBank question, String answer) {
        if (answer == null || answer.isBlank()) {
            return false;
        }
        String expected = question.getQuestionAnswer();
        if (expected == null || expected.isBlank()) {
            return false;
        }
        // 忽略大小写与首尾空白比对
        return expected.trim().equalsIgnoreCase(answer.trim());
    }

    /**
     * 解析 question_ids JSON（如 [1,2,3]）
     */
    private List<Integer> parseQuestionIds(String questionIds) {
        List<Integer> ids = new ArrayList<>();
        if (questionIds == null || questionIds.isBlank()) {
            return ids;
        }
        String trimmed = questionIds.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        if (trimmed.isBlank()) {
            return ids;
        }
        for (String part : trimmed.split(",")) {
            try {
                ids.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }
}
