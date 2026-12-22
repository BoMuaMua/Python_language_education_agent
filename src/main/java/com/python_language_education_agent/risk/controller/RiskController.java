package com.python_language_education_agent.risk.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.risk.entity.InterventionPlan;
import com.python_language_education_agent.risk.entity.RiskChecklist;
import com.python_language_education_agent.risk.entity.vo.RecordRiskVo;
import com.python_language_education_agent.risk.entity.vo.CreatePlanVo;
import com.python_language_education_agent.risk.service.RiskService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 风险评分与干预方案接口（教师/超管角色）
 */
@RestController
@RequestMapping("/api/risk")
@RequireRole({2, 3})
@Slf4j
public class RiskController {

    private final RiskService riskService;

    public RiskController(RiskService riskService) {
        this.riskService = riskService;
    }

    /**
     * POST /api/risk/assess/{studentId} — 计算学生风险评分
     */
    @PostMapping("/assess/{studentId}")
    public Result<Map<String, Object>> assessRisk(@PathVariable Integer studentId) {
        log.info("RiskController.assessRisk 事件流: 进入, studentId=" + studentId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(riskService.assessRisk(studentId));
        log.info("RiskController.assessRisk 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/risk/record — 记录风险项
     */
    @PostMapping("/record")
    public Result<Map<String, Object>> recordRisk(@RequestBody RecordRiskVo vo) {
        log.info("RiskController.recordRisk 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer checklistId = riskService.recordRisk(vo.getPlanId(), vo.getStudentId(), vo.getUnitId(), vo.getRiskType(), vo.getRiskDetail());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("checklistId", checklistId);
        result = Result.success(data);
        log.info("RiskController.recordRisk 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/risk/plan/{planId}/risks — 查询方案下风险项
     */
    @GetMapping("/plan/{planId}/risks")
    public Result<List<RiskChecklist>> getPlanRisks(@PathVariable Integer planId) {
        log.info("RiskController.getPlanRisks 事件流: 进入, planId=" + planId);
        Result<List<RiskChecklist>> result; // 事件流日志临时变量
        result = Result.success(riskService.getPlanRisks(planId));
        log.info("RiskController.getPlanRisks 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/risk/student/{studentId} — 查询学生风险项
     */
    @GetMapping("/student/{studentId}")
    public Result<List<RiskChecklist>> getStudentRisks(@PathVariable Integer studentId) {
        log.info("RiskController.getStudentRisks 事件流: 进入, studentId=" + studentId);
        Result<List<RiskChecklist>> result; // 事件流日志临时变量
        result = Result.success(riskService.getStudentRisks(studentId));
        log.info("RiskController.getStudentRisks 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/risk/plan — 创建干预方案
     */
    @PostMapping("/plan")
    public Result<Map<String, Object>> createPlan(@RequestBody CreatePlanVo vo) {
        log.info("RiskController.createPlan 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer teacherId = getCurrentUserId();

        Integer planId = riskService.createPlan(teacherId, vo.getStudentId(), vo.getRiskLevel(), vo.getContent());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("planId", planId);
        result = Result.success(data);
        log.info("RiskController.createPlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/risk/plan/{planId}/issue — 下发干预方案
     */
    @PostMapping("/plan/{planId}/issue")
    public Result<Void> issuePlan(@PathVariable Integer planId) {
        log.info("RiskController.issuePlan 事件流: 进入, planId=" + planId);
        Result<Void> result; // 事件流日志临时变量
        riskService.issuePlan(planId, getCurrentUserId());
        result = Result.success(null);
        log.info("RiskController.issuePlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/risk/plan/{planId}/complete — 完成干预方案
     */
    @PostMapping("/plan/{planId}/complete")
    public Result<Void> completePlan(@PathVariable Integer planId) {
        log.info("RiskController.completePlan 事件流: 进入, planId=" + planId);
        Result<Void> result; // 事件流日志临时变量
        riskService.completePlan(planId, getCurrentUserId());
        result = Result.success(null);
        log.info("RiskController.completePlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/risk/plan/{planId} — 干预方案详情
     */
    @GetMapping("/plan/{planId}")
    public Result<InterventionPlan> getPlan(@PathVariable Integer planId) {
        log.info("RiskController.getPlan 事件流: 进入, planId=" + planId);
        Result<InterventionPlan> result; // 事件流日志临时变量
        result = Result.success(riskService.getPlan(planId));
        log.info("RiskController.getPlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/risk/plan/student/{studentId} — 学生干预方案列表
     */
    @GetMapping("/plan/student/{studentId}")
    public Result<List<InterventionPlan>> getStudentPlans(@PathVariable Integer studentId) {
        log.info("RiskController.getStudentPlans 事件流: 进入, studentId=" + studentId);
        Result<List<InterventionPlan>> result; // 事件流日志临时变量
        result = Result.success(riskService.getStudentPlans(studentId));
        log.info("RiskController.getStudentPlans 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/risk/plan/teacher — 我的干预方案列表
     */
    @GetMapping("/plan/teacher")
    public Result<List<InterventionPlan>> getTeacherPlans() {
        log.info("RiskController.getTeacherPlans 事件流: 进入");
        Result<List<InterventionPlan>> result; // 事件流日志临时变量
        result = Result.success(riskService.getTeacherPlans(getCurrentUserId()));
        log.info("RiskController.getTeacherPlans 事件流: 返回, 结果: " + result);
        return result;
    }

    private Integer getCurrentUserId() {
        log.info("RiskController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        result = user.getUserId();
        log.info("RiskController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

}