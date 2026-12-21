package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.InterventionPlan;
import com.python_language_education_agent.entity.LearningSession;
import com.python_language_education_agent.entity.RiskChecklist;
import com.python_language_education_agent.mapper.InterventionPlanMapper;
import com.python_language_education_agent.mapper.LearningSessionMapper;
import com.python_language_education_agent.mapper.RiskChecklistMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 风险评分服务（外环干预侧 UC-08）
 * 基于学习会话的 failCount/helpCount/currentLevel 计算学生风险分，
 * 生成风险项清单（RiskChecklist），并支持干预方案（InterventionPlan）的创建与下发。
 */
@Service
public class RiskService {

    private final RiskChecklistMapper riskMapper;
    private final InterventionPlanMapper planMapper;
    private final LearningSessionMapper sessionMapper;

    public RiskService(RiskChecklistMapper riskMapper, InterventionPlanMapper planMapper, LearningSessionMapper sessionMapper) {
        this.riskMapper = riskMapper;
        this.planMapper = planMapper;
        this.sessionMapper = sessionMapper;
    }

    /**
     * 计算学生风险评分
     * 规则：
     * - 失败次数 failCount >= 3 → 连续失败风险（权重 2）
     * - 求助次数 helpCount >= 3 → 求助过多风险（权重 2）
     * - 披露等级 currentLevel >= 3 → 披露等级过高风险（权重 3）
     * - 三项均不触发 → 无风险
     *
     * @param studentId 学生 ID
     * @return 风险评分结果
     */
    public Map<String, Object> assessRisk(Integer studentId) {
        List<LearningSession> sessions = sessionMapper.findByUserId(studentId);
        List<Map<String, Object>> riskItems = new ArrayList<>();
        int totalScore = 0;

        for (LearningSession s : sessions) {
            int fail = s.getFailCount() == null ? 0 : s.getFailCount();
            int help = s.getHelpCount() == null ? 0 : s.getHelpCount();
            int level = s.getCurrentLevel() == null ? 1 : s.getCurrentLevel();

            if (fail >= 3) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("sessionId", s.getSessionId());
                item.put("riskType", 1);
                item.put("riskTypeName", "连续失败");
                item.put("detail", "失败次数达到 " + fail);
                item.put("weight", 2);
                riskItems.add(item);
                totalScore += 2;
            }
            if (help >= 3) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("sessionId", s.getSessionId());
                item.put("riskType", 3);
                item.put("riskTypeName", "求助过多");
                item.put("detail", "求助次数达到 " + help);
                item.put("weight", 2);
                riskItems.add(item);
                totalScore += 2;
            }
            if (level >= 3) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("sessionId", s.getSessionId());
                item.put("riskType", 4);
                item.put("riskTypeName", "披露等级过高");
                item.put("detail", "披露等级达到 " + level);
                item.put("weight", 3);
                riskItems.add(item);
                totalScore += 3;
            }
        }

        int riskLevel = totalScore >= 5 ? 3 : (totalScore >= 3 ? 2 : (totalScore > 0 ? 1 : 0));
        String riskLevelName = switch (riskLevel) {
            case 3 -> "高";
            case 2 -> "中";
            case 1 -> "低";
            default -> "无风险";
        };

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", studentId);
        result.put("totalScore", totalScore);
        result.put("riskLevel", riskLevel);
        result.put("riskLevelName", riskLevelName);
        result.put("riskItems", riskItems);
        return result;
    }

    /**
     * 记录风险项（挂到指定干预方案下）
     */
    public Integer recordRisk(Integer planId, Integer studentId, Integer unitId, Integer riskType, String riskDetail) {
        if (planId == null || planId <= 0) {
            throw new BusinessException("干预方案 ID 无效");
        }
        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }
        if (riskType == null || riskType < 1 || riskType > 5) {
            throw new BusinessException("风险类型无效(1-5)");
        }
        RiskChecklist checklist = new RiskChecklist();
        checklist.setPlanId(planId);
        checklist.setStudentId(studentId);
        checklist.setUnitId(unitId);
        checklist.setRiskType(riskType);
        checklist.setRiskDetail(riskDetail);
        checklist.setCreateTime(LocalDateTime.now());
        return riskMapper.insert(checklist);
    }

    /**
     * 查询干预方案下的风险项
     */
    public List<RiskChecklist> getPlanRisks(Integer planId) {
        if (planId == null || planId <= 0) {
            throw new BusinessException("干预方案 ID 无效");
        }
        return riskMapper.findByPlanId(planId);
    }

    /**
     * 查询学生风险项列表
     */
    public List<RiskChecklist> getStudentRisks(Integer studentId) {
        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }
        return riskMapper.findByStudentId(studentId);
    }

    /**
     * 创建干预方案
     */
    public Integer createPlan(Integer teacherId, Integer studentId, Integer riskLevel, String content) {
        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }
        if (riskLevel == null || riskLevel < 1 || riskLevel > 3) {
            throw new BusinessException("风险等级无效(1-3)");
        }
        if (content == null || content.isBlank()) {
            throw new BusinessException("干预方案内容不能为空");
        }
        InterventionPlan plan = new InterventionPlan();
        plan.setTeacherId(teacherId);
        plan.setStudentId(studentId);
        plan.setRiskLevel(riskLevel);
        plan.setContent(content);
        plan.setStatus(0);
        plan.setCreateTime(LocalDateTime.now());
        return planMapper.insert(plan);
    }

    /**
     * 下发干预方案（草稿 → 已下发）
     */
    public void issuePlan(Integer planId, Integer teacherId) {
        InterventionPlan plan = planMapper.findByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("干预方案不存在");
        }
        if (!plan.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作他人创建的干预方案");
        }
        if (plan.getStatus() != 0) {
            throw new BusinessException("仅草稿状态的方案可下发");
        }
        plan.setStatus(1);
        planMapper.update(plan);
    }

    /**
     * 完成干预方案（已下发 → 已完成）
     */
    public void completePlan(Integer planId, Integer teacherId) {
        InterventionPlan plan = planMapper.findByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("干预方案不存在");
        }
        if (!plan.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作他人创建的干预方案");
        }
        if (plan.getStatus() != 1) {
            throw new BusinessException("仅已下发状态的方案可标记完成");
        }
        plan.setStatus(2);
        planMapper.update(plan);
    }

    /**
     * 查询干预方案详情
     */
    public InterventionPlan getPlan(Integer planId) {
        InterventionPlan plan = planMapper.findByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("干预方案不存在");
        }
        return plan;
    }

    /**
     * 按学生查询干预方案
     */
    public List<InterventionPlan> getStudentPlans(Integer studentId) {
        return planMapper.findByStudentId(studentId);
    }

    /**
     * 按教师查询干预方案
     */
    public List<InterventionPlan> getTeacherPlans(Integer teacherId) {
        return planMapper.findByTeacherId(teacherId);
    }
}
