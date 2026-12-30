package com.python_language_education_agent.practice.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.practice.entity.Practice;
import com.python_language_education_agent.question.entity.QuestionBank;
import com.python_language_education_agent.practice.entity.vo.SubmitAnswerVo;
import com.python_language_education_agent.practice.entity.vo.PracticeCreateVo;
import com.python_language_education_agent.practice.entity.vo.PracticeUpdateVo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.python_language_education_agent.practice.service.PracticeService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 练习接口（教师管理练习，学生作答）
 */
@RestController
@RequestMapping("/api/practices")
@Slf4j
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
    public Result<Map<String, Object>> createPractice(@RequestBody PracticeCreateVo vo) {
        log.info("PracticeController.createPractice 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        // VO 转实体，避免实体直收
        Practice practice = new Practice();
        practice.setCourseId(vo.getCourseId());
        practice.setPracticeName(vo.getPracticeName());
        practice.setPracticeDescription(vo.getPracticeDescription());
        practice.setQuestionIds(vo.getQuestionIds());
        practice.setScore(vo.getScore());
        practice.setStatus(vo.getStatus());
        practice.setQuestionSetter(vo.getQuestionSetter());
        if (vo.getDeadline() != null && !vo.getDeadline().isEmpty()) {
            practice.setDeadline(LocalDateTime.parse(vo.getDeadline(), DateTimeFormatter.ISO_DATE_TIME));
        }
        Integer practiceId = practiceService.createPractice(practice, getCurrentUserId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("practiceId", practiceId);
        result = Result.success(data);
        log.info("PracticeController.createPractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/practices — 练习列表
     */
    @GetMapping
    public Result<List<Practice>> listPractices(
            @RequestParam(required = false) Integer questionSetter,
            @RequestParam(required = false) Integer status) {
                log.info("PracticeController.listPractices 事件流: 进入, questionSetter=" + questionSetter + ", status=" + status);
                Result<List<Practice>> result; // 事件流日志临时变量
        result = Result.success(practiceService.listPractices(questionSetter, status));
        log.info("PracticeController.listPractices 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/practices/{practiceId} — 练习详情
     */
    @GetMapping("/{practiceId}")
    public Result<Practice> getPractice(@PathVariable Integer practiceId) {
        log.info("PracticeController.getPractice 事件流: 进入, practiceId=" + practiceId);
        Result<Practice> result; // 事件流日志临时变量
        result = Result.success(practiceService.getPractice(practiceId));
        log.info("PracticeController.getPractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/practices/{practiceId} — 更新练习（出题人/超管）
     */
    @PutMapping("/{practiceId}")
    @RequireRole({2, 3})
    public Result<Practice> updatePractice(@PathVariable Integer practiceId, @RequestBody PracticeUpdateVo vo) {
        log.info("PracticeController.updatePractice 事件流: 进入, practiceId=" + practiceId + ", vo=" + vo);
        Result<Practice> result; // 事件流日志临时变量
        Practice patch = new Practice();
        patch.setCourseId(vo.getCourseId());
        patch.setPracticeName(vo.getPracticeName());
        patch.setPracticeDescription(vo.getPracticeDescription());
        patch.setQuestionIds(vo.getQuestionIds());
        patch.setScore(vo.getScore());
        patch.setStatus(vo.getStatus());
        if (vo.getDeadline() != null && !vo.getDeadline().isEmpty()) {
            patch.setDeadline(LocalDateTime.parse(vo.getDeadline(), DateTimeFormatter.ISO_DATE_TIME));
        }
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        result = Result.success("练习更新成功", practiceService.updatePractice(practiceId, patch,
                user == null ? null : user.getUserId(), user == null ? null : user.getRole()));
        log.info("PracticeController.updatePractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/practices/{practiceId} — 删除练习（出题人/超管，未发布才可删）
     */
    @DeleteMapping("/{practiceId}")
    @RequireRole({2, 3})
    public Result<Void> deletePractice(@PathVariable Integer practiceId) {
        log.info("PracticeController.deletePractice 事件流: 进入, practiceId=" + practiceId);
        Result<Void> result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        practiceService.deletePractice(practiceId,
                user == null ? null : user.getUserId(), user == null ? null : user.getRole());
        result = Result.success("练习已删除", null);
        log.info("PracticeController.deletePractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/practices/{practiceId}/publish — 发布练习（教师/超管）
     */
    @PostMapping("/{practiceId}/publish")
    @RequireRole({2, 3})
    public Result<Void> publishPractice(@PathVariable Integer practiceId) {
        log.info("PracticeController.publishPractice 事件流: 进入, practiceId=" + practiceId);
        Result<Void> result; // 事件流日志临时变量
        practiceService.publishPractice(practiceId, getCurrentUserId());
        result = Result.success(null);
        log.info("PracticeController.publishPractice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/practices/{practiceId}/questions — 练习题目列表
     */
    @GetMapping("/{practiceId}/questions")
    public Result<List<QuestionBank>> getPracticeQuestions(@PathVariable Integer practiceId) {
        log.info("PracticeController.getPracticeQuestions 事件流: 进入, practiceId=" + practiceId);
        Result<List<QuestionBank>> result; // 事件流日志临时变量
        result = Result.success(practiceService.getPracticeQuestions(practiceId));
        log.info("PracticeController.getPracticeQuestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/practices/{practiceId}/answer — 提交答案
     */
    @PostMapping("/{practiceId}/answer")
    public Result<Map<String, Object>> submitAnswer(@PathVariable Integer practiceId, @RequestBody SubmitAnswerVo vo) {
        log.info("PracticeController.submitAnswer 事件流: 进入, practiceId=" + practiceId + ", vo=" + vo);
        Result<Map<String, Object>> __logResult; // 事件流日志临时变量
        Map<String, Object> result = practiceService.submitAnswer(getCurrentUserId(), practiceId, vo.getQuestionId(), vo.getAnswer(), vo.getTipLevel(), vo.getErrorType());
        __logResult = Result.success(result);
        log.info("PracticeController.submitAnswer 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }

    /**
     * GET /api/practices/{practiceId}/report — 学生练习报告
     */
    @GetMapping("/{practiceId}/report")
    public Result<Map<String, Object>> getPracticeReport(@PathVariable Integer practiceId) {
        log.info("PracticeController.getPracticeReport 事件流: 进入, practiceId=" + practiceId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(practiceService.getPracticeReport(getCurrentUserId(), practiceId));
        log.info("PracticeController.getPracticeReport 事件流: 返回, 结果: " + result);
        return result;
    }

    private Integer getCurrentUserId() {
        log.info("PracticeController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        result = user.getUserId();
        log.info("PracticeController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

}