package com.python_language_education_agent.question.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.question.entity.QuestionBank;
import com.python_language_education_agent.question.entity.vo.GuideTipVo;
import com.python_language_education_agent.question.entity.vo.QuestionCreateVo;
import com.python_language_education_agent.question.entity.vo.QuestionUpdateVo;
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
    public Result<Map<String, Object>> createQuestion(@RequestBody QuestionCreateVo vo) {
        log.info("QuestionBankController.createQuestion 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        // VO 转实体，避免实体直收
        QuestionBank question = toEntity(vo);
        Integer questionId = questionService.createQuestion(question);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("questionId", questionId);
        result = Result.success(data);
        log.info("QuestionBankController.createQuestion 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/questions — 题目列表（可按节/难度筛选）
     */
    @GetMapping
    public Result<List<QuestionBank>> listQuestions(
            @RequestParam(required = false) Integer sectionId,
            @RequestParam(required = false) Integer difficulty) {
                log.info("QuestionBankController.listQuestions 事件流: 进入, sectionId=" + sectionId + ", difficulty=" + difficulty);
                Result<List<QuestionBank>> result; // 事件流日志临时变量
        result = Result.success(questionService.listQuestions(sectionId, difficulty));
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
    public Result<Void> updateQuestion(@PathVariable Integer questionId, @RequestBody QuestionUpdateVo vo) {
        log.info("QuestionBankController.updateQuestion 事件流: 进入, questionId=" + questionId + ", vo=" + vo);
        Result<Void> result; // 事件流日志临时变量
        QuestionBank question = toEntity(vo);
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
     * POST /api/questions/{questionId}/guide-tip — 大模型渐进式引导提示
     * 把题目和引导等级喂给大模型, 生成不含正确答案的渐进式引导提示
     */
    @PostMapping("/{questionId}/guide-tip")
    public Result<Map<String, Object>> getGuideTip(@PathVariable Integer questionId, @RequestBody GuideTipVo vo) {
        log.info("QuestionBankController.getGuideTip 事件流: 进入, questionId=" + questionId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(questionService.generateGuideTip(questionId, vo.getTipLevel()));
        log.info("QuestionBankController.getGuideTip 事件流: 返回, 结果: " + result);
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

    /**
     * 创建VO转题目实体
     */
    private QuestionBank toEntity(QuestionCreateVo vo) {
        QuestionBank question = new QuestionBank();
        question.setQuestionType(vo.getQuestionType());
        question.setQuestionContent(vo.getQuestionContent());
        question.setQuestionOptions(vo.getQuestionOptions());
        question.setQuestionAnswer(vo.getQuestionAnswer());
        question.setQuestionAnswerJson(vo.getQuestionAnswerJson());
        question.setQuestionAnalysis(vo.getQuestionAnalysis());
        question.setDifficulty(vo.getDifficulty());
        question.setSectionId(vo.getSectionId());
        question.setSuggestionScore(vo.getSuggestionScore());
        return question;
    }

    /**
     * 更新VO转题目实体
     */
    private QuestionBank toEntity(QuestionUpdateVo vo) {
        QuestionBank question = new QuestionBank();
        question.setQuestionType(vo.getQuestionType());
        question.setQuestionContent(vo.getQuestionContent());
        question.setQuestionOptions(vo.getQuestionOptions());
        question.setQuestionAnswer(vo.getQuestionAnswer());
        question.setQuestionAnswerJson(vo.getQuestionAnswerJson());
        question.setQuestionAnalysis(vo.getQuestionAnalysis());
        question.setDifficulty(vo.getDifficulty());
        question.setSectionId(vo.getSectionId());
        question.setSuggestionScore(vo.getSuggestionScore());
        return question;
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
