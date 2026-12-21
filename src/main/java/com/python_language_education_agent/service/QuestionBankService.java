package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.QuestionBank;
import com.python_language_education_agent.mapper.QuestionBankMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库服务：题目 CRUD + 分级提示披露
 */
@Service
public class QuestionBankService {

    private final QuestionBankMapper mapper;

    public QuestionBankService(QuestionBankMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 创建题目
     */
    public Integer createQuestion(QuestionBank question) {
        if (question.getQuestionType() == null || question.getQuestionType().isBlank()) {
            throw new BusinessException("题目类型不能为空");
        }
        if (question.getQuestionContent() == null || question.getQuestionContent().isBlank()) {
            throw new BusinessException("题目内容不能为空");
        }
        if (question.getDifficulty() == null || question.getDifficulty() < 1 || question.getDifficulty() > 3) {
            throw new BusinessException("难度无效(1-3)");
        }
        return mapper.insert(question);
    }

    /**
     * 题目详情
     */
    public QuestionBank getQuestion(Integer questionId) {
        QuestionBank question = mapper.findByQuestionId(questionId);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        return question;
    }

    /**
     * 更新题目
     */
    public void updateQuestion(QuestionBank question) {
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
        if (mapper.findByQuestionId(questionId) == null) {
            throw new BusinessException("题目不存在");
        }
        mapper.delete(questionId);
    }

    /**
     * 题目列表（按语法单元/难度/章节筛选）
     */
    public List<QuestionBank> listQuestions(String grammarUnit, Integer difficulty, Integer chapId) {
        if (grammarUnit != null && !grammarUnit.isBlank()) {
            return mapper.findByGrammarUnit(grammarUnit);
        }
        if (difficulty != null) {
            return mapper.findByDifficulty(difficulty);
        }
        if (chapId != null) {
            return mapper.findByChapId(chapId);
        }
        return mapper.findAll();
    }

    /**
     * 按 ID 列表查询题目
     */
    public List<QuestionBank> getQuestionsByIds(List<Integer> ids) {
        return mapper.findByIds(ids);
    }

    /**
     * 题目总数
     */
    public long countQuestions() {
        return mapper.count();
    }

    /**
     * 分级提示披露：按 tipLevel 返回对应提示（0=无提示, 1-4=对应提示）
     * 提示内容不返回答案，只返回 tip 字段
     */
    public Map<String, Object> getTips(Integer questionId, Integer tipLevel) {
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
        return result;
    }
}
