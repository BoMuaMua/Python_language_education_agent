package com.python_language_education_agent.question.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.question.entity.QuestionBank;
import com.python_language_education_agent.question.mapper.QuestionBankMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库服务：题目 CRUD + 分级提示披露
 */
@Service
@Slf4j
public class QuestionBankService {

    private final QuestionBankMapper mapper;

    public QuestionBankService(QuestionBankMapper mapper) {
        this.mapper = mapper;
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
        log.info("QuestionBankService.createQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 题目详情
     */
    public QuestionBank getQuestion(Integer questionId) {
        log.info("QuestionBankService.getQuestion 事件流: 进入, questionId=" + questionId);
        QuestionBank result; // 事件流日志临时变量
        QuestionBank question = mapper.findByQuestionId(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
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
    }

    /**
     * 题目列表（按章节/难度/节筛选）
     */
    public List<QuestionBank> listQuestions(Integer sectionId, Integer difficulty, Integer chapId) {
        log.info("QuestionBankService.listQuestions 事件流: 进入, sectionId=" + sectionId + ", difficulty=" + difficulty + ", chapId=" + chapId);
        List<QuestionBank> result; // 事件流日志临时变量
        if (sectionId != null) {
            result = mapper.findBySectionId(sectionId);
            log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: " + result);
            return result;
        }
        if (difficulty != null) {
            result = mapper.findByDifficulty(difficulty);
            log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: " + result);
            return result;
        }
        if (chapId != null) {
            result = mapper.findByChapId(chapId);
            log.info("QuestionBankService.listQuestions 事件流: 返回, 结果: " + result);
            return result;
        }
        result = mapper.findAll();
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
        result = mapper.count();
        log.info("QuestionBankService.countQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 分级提示披露：按 tipLevel 返回对应提示（0=无提示, 1-4=对应提示）
     * 提示内容不返回答案，只返回 tip 字段
     */
    public Map<String, Object> getTips(Integer questionId, Integer tipLevel) {
        log.info("QuestionBankService.getTips 事件流: 进入, questionId=" + questionId + ", tipLevel=" + tipLevel);
        Map<String, Object> __logResult; // 事件流日志临时变量
        QuestionBank question = mapper.findByQuestionId(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        if (tipLevel == null || tipLevel < 0 || tipLevel > 4) {
            throw new BusinessException("提示等级无效(0-4)");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("questionId", questionId);
        result.put("tipLevel", tipLevel);

        String[] tips = {question.getTip1(), question.getTip2(), question.getTip3(), question.getTip4()};
        // 披露到第 tipLevel 级：返回前 tipLevel 个提示
        for (int i = 0; i < tipLevel && i < tips.length; i++) {
            result.put("tip" + (i + 1), tips[i]);
        }
        __logResult = result;
        log.info("QuestionBankService.getTips 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }
}
