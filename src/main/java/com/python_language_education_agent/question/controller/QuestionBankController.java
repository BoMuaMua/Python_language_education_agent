package com.python_language_education_agent.question.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.question.entity.QuestionBank;
import com.python_language_education_agent.question.service.QuestionBankService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库接口（教师/超管可管理，学生可读）
 */
@RestController
@RequestMapping("/api/questions")
@Slf4j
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
        log.info("QuestionBankController.createQuestion 事件流: 进入, question=" + question);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer questionId = questionService.createQuestion(question);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("questionId", questionId);
        result = Result.success(data);
        log.info("QuestionBankController.createQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/questions — 题目列表（可按节/难度/章节筛选）
     */
    @GetMapping
    public Result<List<QuestionBank>> listQuestions(
            @RequestParam(required = false) Integer sectionId,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) Integer chapId) {
                log.info("QuestionBankController.listQuestions 事件流: 进入, sectionId=" + sectionId + ", difficulty=" + difficulty + ", chapId=" + chapId);
                Result<List<QuestionBank>> result; // 事件流日志临时变量
        result = Result.success(questionService.listQuestions(sectionId, difficulty, chapId));
        log.info("QuestionBankController.listQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/questions/{questionId} — 题目详情
     */
    @GetMapping("/{questionId}")
    public Result<QuestionBank> getQuestion(@PathVariable Integer questionId) {
        log.info("QuestionBankController.getQuestion 事件流: 进入, questionId=" + questionId);
        Result<QuestionBank> result; // 事件流日志临时变量
        result = Result.success(questionService.getQuestion(questionId));
        log.info("QuestionBankController.getQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/questions/{questionId} — 更新题目（教师/超管）
     */
    @PutMapping("/{questionId}")
    @RequireRole({2, 3})
    public Result<Void> updateQuestion(@PathVariable Integer questionId, @RequestBody QuestionBank question) {
        log.info("QuestionBankController.updateQuestion 事件流: 进入, questionId=" + questionId + ", question=" + question);
        Result<Void> result; // 事件流日志临时变量
        question.setQuestionId(questionId);
        questionService.updateQuestion(question);
        result = Result.success(null);
        log.info("QuestionBankController.updateQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/questions/{questionId} — 删除题目（教师/超管）
     */
    @DeleteMapping("/{questionId}")
    @RequireRole({2, 3})
    public Result<Void> deleteQuestion(@PathVariable Integer questionId) {
        log.info("QuestionBankController.deleteQuestion 事件流: 进入, questionId=" + questionId);
        Result<Void> result; // 事件流日志临时变量
        questionService.deleteQuestion(questionId);
        result = Result.success(null);
        log.info("QuestionBankController.deleteQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/questions/{questionId}/tips — 分级提示披露
     */
    @GetMapping("/{questionId}/tips")
    public Result<Map<String, Object>> getTips(@PathVariable Integer questionId, @RequestParam Integer tipLevel) {
        log.info("QuestionBankController.getTips 事件流: 进入, questionId=" + questionId + ", tipLevel=" + tipLevel);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(questionService.getTips(questionId, tipLevel));
        log.info("QuestionBankController.getTips 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/questions/count — 题目总数
     */
    @GetMapping("/count")
    public Result<Map<String, Object>> countQuestions() {
        log.info("QuestionBankController.countQuestions 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("count", questionService.countQuestions());
        result = Result.success(data);
        log.info("QuestionBankController.countQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    private Integer getCurrentUserId() {
        log.info("QuestionBankController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        result = user.getUserId();
        log.info("QuestionBankController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
