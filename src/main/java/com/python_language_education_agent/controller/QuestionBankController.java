package com.python_language_education_agent.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.QuestionBank;
import com.python_language_education_agent.service.QuestionBankService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库接口（教师/超管可管理，学生可读）
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionBankController {

    private final QuestionBankService questionService;

    public QuestionBankController(QuestionBankService questionService) {
        this.questionService = questionService;
    }

    /**
     * POST /api/questions — 创建题目（教师/超管）
     */
    @PostMapping
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createQuestion(@RequestBody QuestionBank question) {
        Integer questionId = questionService.createQuestion(question);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("questionId", questionId);
        return Result.success(data);
    }

    /**
     * GET /api/questions — 题目列表（可按语法单元/难度/章节筛选）
     */
    @GetMapping
    public Result<List<QuestionBank>> listQuestions(
            @RequestParam(required = false) String grammarUnit,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) Integer chapId) {
        return Result.success(questionService.listQuestions(grammarUnit, difficulty, chapId));
    }

    /**
     * GET /api/questions/{questionId} — 题目详情
     */
    @GetMapping("/{questionId}")
    public Result<QuestionBank> getQuestion(@PathVariable Integer questionId) {
        return Result.success(questionService.getQuestion(questionId));
    }

    /**
     * PUT /api/questions/{questionId} — 更新题目（教师/超管）
     */
    @PutMapping("/{questionId}")
    @RequireRole({2, 3})
    public Result<Void> updateQuestion(@PathVariable Integer questionId, @RequestBody QuestionBank question) {
        question.setQuestionId(questionId);
        questionService.updateQuestion(question);
        return Result.success(null);
    }

    /**
     * DELETE /api/questions/{questionId} — 删除题目（教师/超管）
     */
    @DeleteMapping("/{questionId}")
    @RequireRole({2, 3})
    public Result<Void> deleteQuestion(@PathVariable Integer questionId) {
        questionService.deleteQuestion(questionId);
        return Result.success(null);
    }

    /**
     * GET /api/questions/{questionId}/tips — 分级提示披露
     */
    @GetMapping("/{questionId}/tips")
    public Result<Map<String, Object>> getTips(@PathVariable Integer questionId, @RequestParam Integer tipLevel) {
        return Result.success(questionService.getTips(questionId, tipLevel));
    }

    /**
     * GET /api/questions/count — 题目总数
     */
    @GetMapping("/count")
    public Result<Map<String, Object>> countQuestions() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("count", questionService.countQuestions());
        return Result.success(data);
    }

    private Integer getCurrentUserId() {
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        return user.getUserId();
    }
}
