package com.python_language_education_agent.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.InterventionPlan;
import com.python_language_education_agent.entity.RiskChecklist;
import com.python_language_education_agent.service.RiskService;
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
        return Result.success(riskService.assessRisk(studentId));
    }

    /**
     * POST /api/risk/record — 记录风险项
     */
    @PostMapping("/record")
    public Result<Map<String, Object>> recordRisk(@RequestBody Map<String, Object> body) {
        Integer planId = toInteger(body.get("planId"));
        Integer studentId = toInteger(body.get("studentId"));
        Integer unitId = body.get("unitId") != null ? toInteger(body.get("unitId")) : null;
        Integer riskType = toInteger(body.get("riskType"));
        String riskDetail = body.get("riskDetail") != null ? String.valueOf(body.get("riskDetail")) : null;

        Integer checklistId = riskService.recordRisk(planId, studentId, unitId, riskType, riskDetail);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("checklistId", checklistId);
        return Result.success(data);
    }

    /**
     * GET /api/risk/plan/{planId}/risks — 查询方案下风险项
     */
    @GetMapping("/plan/{planId}/risks")
    public Result<List<RiskChecklist>> getPlanRisks(@PathVariable Integer planId) {
        return Result.success(riskService.getPlanRisks(planId));
    }

    /**
     * GET /api/risk/student/{studentId} — 查询学生风险项
     */
    @GetMapping("/student/{studentId}")
    public Result<List<RiskChecklist>> getStudentRisks(@PathVariable Integer studentId) {
        return Result.success(riskService.getStudentRisks(studentId));
    }

    /**
     * POST /api/risk/plan — 创建干预方案
     */
    @PostMapping("/plan")
    public Result<Map<String, Object>> createPlan(@RequestBody Map<String, Object> body) {
        Integer studentId = toInteger(body.get("studentId"));
        Integer riskLevel = toInteger(body.get("riskLevel"));
        String content = body.get("content") != null ? String.valueOf(body.get("content")) : null;
        Integer teacherId = getCurrentUserId();

        Integer planId = riskService.createPlan(teacherId, studentId, riskLevel, content);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("planId", planId);
        return Result.success(data);
    }

    /**
     * POST /api/risk/plan/{planId}/issue — 下发干预方案
     */
    @PostMapping("/plan/{planId}/issue")
    public Result<Void> issuePlan(@PathVariable Integer planId) {
        riskService.issuePlan(planId, getCurrentUserId());
        return Result.success(null);
    }

    /**
     * POST /api/risk/plan/{planId}/complete — 完成干预方案
     */
    @PostMapping("/plan/{planId}/complete")
    public Result<Void> completePlan(@PathVariable Integer planId) {
        riskService.completePlan(planId, getCurrentUserId());
        return Result.success(null);
    }

    /**
     * GET /api/risk/plan/{planId} — 干预方案详情
     */
    @GetMapping("/plan/{planId}")
    public Result<InterventionPlan> getPlan(@PathVariable Integer planId) {
        return Result.success(riskService.getPlan(planId));
    }

    /**
     * GET /api/risk/plan/student/{studentId} — 学生干预方案列表
     */
    @GetMapping("/plan/student/{studentId}")
    public Result<List<InterventionPlan>> getStudentPlans(@PathVariable Integer studentId) {
        return Result.success(riskService.getStudentPlans(studentId));
    }

    /**
     * GET /api/risk/plan/teacher — 我的干预方案列表
     */
    @GetMapping("/plan/teacher")
    public Result<List<InterventionPlan>> getTeacherPlans() {
        return Result.success(riskService.getTeacherPlans(getCurrentUserId()));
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
