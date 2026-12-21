package com.python_language_education_agent.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.Practice;
import com.python_language_education_agent.entity.QuestionBank;
import com.python_language_education_agent.service.PracticeService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 练习接口（教师管理练习，学生作答）
 */
@RestController
@RequestMapping("/api/practices")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    /**
     * POST /api/practices — 创建练习（教师/超管）
     */
    @PostMapping
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createPractice(@RequestBody Practice practice) {
        Integer practiceId = practiceService.createPractice(practice, getCurrentUserId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("practiceId", practiceId);
        return Result.success(data);
    }

    /**
     * GET /api/practices — 练习列表
     */
    @GetMapping
    public Result<List<Practice>> listPractices(
            @RequestParam(required = false) Integer questionSetter,
            @RequestParam(required = false) Integer status) {
        return Result.success(practiceService.listPractices(questionSetter, status));
    }

    /**
     * GET /api/practices/{practiceId} — 练习详情
     */
    @GetMapping("/{practiceId}")
    public Result<Practice> getPractice(@PathVariable Integer practiceId) {
        return Result.success(practiceService.getPractice(practiceId));
    }

    /**
     * POST /api/practices/{practiceId}/publish — 发布练习（教师/超管）
     */
    @PostMapping("/{practiceId}/publish")
    @RequireRole({2, 3})
    public Result<Void> publishPractice(@PathVariable Integer practiceId) {
        practiceService.publishPractice(practiceId, getCurrentUserId());
        return Result.success(null);
    }

    /**
     * GET /api/practices/{practiceId}/questions — 练习题目列表
     */
    @GetMapping("/{practiceId}/questions")
    public Result<List<QuestionBank>> getPracticeQuestions(@PathVariable Integer practiceId) {
        return Result.success(practiceService.getPracticeQuestions(practiceId));
    }

    /**
     * POST /api/practices/{practiceId}/answer — 提交答案
     */
    @PostMapping("/{practiceId}/answer")
    public Result<Map<String, Object>> submitAnswer(@PathVariable Integer practiceId, @RequestBody Map<String, Object> body) {
        Integer questionId = toInteger(body.get("questionId"));
        String answer = body.get("answer") != null ? String.valueOf(body.get("answer")) : null;
        Integer tipLevel = body.get("tipLevel") != null ? toInteger(body.get("tipLevel")) : null;
        String errorType = body.get("errorType") != null ? String.valueOf(body.get("errorType")) : null;

        Map<String, Object> result = practiceService.submitAnswer(getCurrentUserId(), practiceId, questionId, answer, tipLevel, errorType);
        return Result.success(result);
    }

    /**
     * GET /api/practices/{practiceId}/report — 学生练习报告
     */
    @GetMapping("/{practiceId}/report")
    public Result<Map<String, Object>> getPracticeReport(@PathVariable Integer practiceId) {
        return Result.success(practiceService.getPracticeReport(getCurrentUserId(), practiceId));
    }

    private Integer getCurrentUserId() {
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        return user.getUserId();
    }

    private Integer toInteger(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try {
            return Integer.parseInt(String.valueOf(val));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
