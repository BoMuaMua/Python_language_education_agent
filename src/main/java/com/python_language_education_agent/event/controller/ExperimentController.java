package com.python_language_education_agent.event.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.event.entity.vo.ExperimentAttemptVo;
import com.python_language_education_agent.event.entity.vo.ExperimentStartVo;
import com.python_language_education_agent.event.service.ExperimentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 披露策略量化对照实验接口 (E-03)
 * <p>
 * 教师/超管: 创建实验、查看报告、实验列表；学生: 记录答题数据。
 */
@RestController
@RequestMapping("/api/experiment")
@Slf4j
public class ExperimentController {

    private final ExperimentService experimentService;

    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    /**
     * POST /api/experiment/start — 创建对照实验 (教师/超管)
     */
    @PostMapping("/start")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> startExperiment(@RequestBody ExperimentStartVo vo) {
        log.info("ExperimentController.startExperiment 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(experimentService.startExperiment(
                vo.getExperimentName(), vo.getQuestionIds(), vo.getUserIds(), vo.getStrategy()));
        log.info("ExperimentController.startExperiment 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/experiment/attempt — 记录答题实验数据 (学生可用)
     */
    @PostMapping("/attempt")
    public Result<Map<String, Object>> recordAttempt(@RequestBody ExperimentAttemptVo vo) {
        log.info("ExperimentController.recordAttempt 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        result = Result.success(experimentService.recordAttempt(
                vo.getExperimentName(), userId, vo.getQuestionId(), vo.getStrategy(),
                Boolean.TRUE.equals(vo.getPassed()),
                vo.getHintConsumed() != null ? vo.getHintConsumed() : 0,
                vo.getTimeSpentSec() != null ? vo.getTimeSpentSec() : 0,
                Boolean.TRUE.equals(vo.getRetrySuccess()),
                vo.getAttemptNo() != null ? vo.getAttemptNo() : 1));
        log.info("ExperimentController.recordAttempt 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/experiment/report/{experimentName} — 获取对照报告 (教师/超管)
     */
    @GetMapping("/report/{experimentName}")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> getComparisonReport(@PathVariable String experimentName) {
        log.info("ExperimentController.getComparisonReport 事件流: 进入, experimentName=" + experimentName);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(experimentService.getComparisonReport(experimentName));
        log.info("ExperimentController.getComparisonReport 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/experiment/list — 实验列表 (教师/超管)
     */
    @GetMapping("/list")
    @RequireRole({2, 3})
    public Result<List<Map<String, Object>>> getExperimentList() {
        log.info("ExperimentController.getExperimentList 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        result = Result.success(experimentService.getExperimentList());
        log.info("ExperimentController.getExperimentList 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 从 UserContext 取当前用户 ID，未登录抛 401
     */
    private Integer getCurrentUserId() {
        log.info("ExperimentController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        result = user.getUserId();
        log.info("ExperimentController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
