package com.python_language_education_agent.risk.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.risk.entity.InterventionPlan;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.risk.entity.RiskChecklist;
import com.python_language_education_agent.risk.mapper.InterventionPlanMapper;
import com.python_language_education_agent.session.mapper.LearningSessionMapper;
import com.python_language_education_agent.risk.mapper.RiskChecklistMapper;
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
@Slf4j
public class RiskService {

    private final RiskChecklistMapper riskMapper;
    private final InterventionPlanMapper planMapper;
    private final LearningSessionMapper sessionMapper;
    private final RedisUtil redisUtil;

    public RiskService(RiskChecklistMapper riskMapper, InterventionPlanMapper planMapper, LearningSessionMapper sessionMapper, RedisUtil redisUtil) {
        this.riskMapper = riskMapper;
        this.planMapper = planMapper;
        this.sessionMapper = sessionMapper;
        this.redisUtil = redisUtil;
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
        log.info("RiskService.assessRisk 事件流: 进入, studentId=" + studentId);
        Map<String, Object> __logResult; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.riskAssess(studentId);
        Map<String, Object> cached = redisUtil.getCache(cacheKey, Map.class);
        if (cached != null) {
            log.info("RiskService.assessRisk 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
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
        redisUtil.putCache(cacheKey, result);
        __logResult = result;
        log.info("RiskService.assessRisk 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }

    /**
     * 记录风险项（挂到指定干预方案下）
     */
    public Integer recordRisk(Integer planId, Integer studentId, Integer unitId, Integer riskType, String riskDetail) {
        log.info("RiskService.recordRisk 事件流: 进入, planId=" + planId + ", studentId=" + studentId + ", unitId=" + unitId + ", riskType=" + riskType + ", riskDetail=" + riskDetail);
        Integer result; // 事件流日志临时变量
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
        result = riskMapper.insert(checklist);
        // 写操作：废弃该方案与该学生的风险清单缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskPlanRisks(planId));
        redisUtil.evict(CacheKeys.riskStudentRisks(studentId));
        log.info("RiskService.recordRisk 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询干预方案下的风险项
     */
    public List<RiskChecklist> getPlanRisks(Integer planId) {
        log.info("RiskService.getPlanRisks 事件流: 进入, planId=" + planId);
        List<RiskChecklist> result; // 事件流日志临时变量
        if (planId == null || planId <= 0) {
            throw new BusinessException("干预方案 ID 无效");
        }
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.riskPlanRisks(planId);
        List<RiskChecklist> cached = redisUtil.getCache(cacheKey, new TypeReference<List<RiskChecklist>>() {});
        if (cached != null) {
            log.info("RiskService.getPlanRisks 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = riskMapper.findByPlanId(planId);
        redisUtil.putCache(cacheKey, result);
        log.info("RiskService.getPlanRisks 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 查询学生风险项列表
     */
    public List<RiskChecklist> getStudentRisks(Integer studentId) {
        log.info("RiskService.getStudentRisks 事件流: 进入, studentId=" + studentId);
        List<RiskChecklist> result; // 事件流日志临时变量
        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.riskStudentRisks(studentId);
        List<RiskChecklist> cached = redisUtil.getCache(cacheKey, new TypeReference<List<RiskChecklist>>() {});
        if (cached != null) {
            log.info("RiskService.getStudentRisks 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = riskMapper.findByStudentId(studentId);
        redisUtil.putCache(cacheKey, result);
        log.info("RiskService.getStudentRisks 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建干预方案
     */
    public Integer createPlan(Integer teacherId, Integer studentId, Integer riskLevel, String content) {
        log.info("RiskService.createPlan 事件流: 进入, teacherId=" + teacherId + ", studentId=" + studentId + ", riskLevel=" + riskLevel + ", content=" + content);
        Integer result; // 事件流日志临时变量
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
        result = planMapper.insert(plan);
        // 写操作：废弃该学生与教师的干预计划列表缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskStudentPlans(studentId));
        redisUtil.evict(CacheKeys.riskTeacherPlans(teacherId));
        log.info("RiskService.createPlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 下发干预方案（草稿 → 已下发）
     */
    public void issuePlan(Integer planId, Integer teacherId) {
        log.info("RiskService.issuePlan 事件流: 进入, planId=" + planId + ", teacherId=" + teacherId);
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
        // 写操作：废弃该方案详情与学生/教师计划列表缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskPlan(planId));
        redisUtil.evict(CacheKeys.riskStudentPlans(plan.getStudentId()));
        redisUtil.evict(CacheKeys.riskTeacherPlans(plan.getTeacherId()));
    }

    /**
     * 完成干预方案（已下发 → 已完成）
     */
    public void completePlan(Integer planId, Integer teacherId) {
        log.info("RiskService.completePlan 事件流: 进入, planId=" + planId + ", teacherId=" + teacherId);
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
        // 写操作：废弃该方案详情与学生/教师计划列表缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskPlan(planId));
        redisUtil.evict(CacheKeys.riskStudentPlans(plan.getStudentId()));
        redisUtil.evict(CacheKeys.riskTeacherPlans(plan.getTeacherId()));
    }

    /**
     * 查询干预方案详情
     */
    public InterventionPlan getPlan(Integer planId) {
        log.info("RiskService.getPlan 事件流: 进入, planId=" + planId);
        InterventionPlan result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.riskPlan(planId);
        InterventionPlan cached = redisUtil.getCache(cacheKey, InterventionPlan.class);
        if (cached != null) {
            log.info("RiskService.getPlan 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        InterventionPlan plan = planMapper.findByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("干预方案不存在");
        }
        redisUtil.putCache(cacheKey, plan);
        result = plan;
        log.info("RiskService.getPlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按学生查询干预方案
     */
    public List<InterventionPlan> getStudentPlans(Integer studentId) {
        log.info("RiskService.getStudentPlans 事件流: 进入, studentId=" + studentId);
        List<InterventionPlan> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.riskStudentPlans(studentId);
        List<InterventionPlan> cached = redisUtil.getCache(cacheKey, new TypeReference<List<InterventionPlan>>() {});
        if (cached != null) {
            log.info("RiskService.getStudentPlans 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = planMapper.findByStudentId(studentId);
        redisUtil.putCache(cacheKey, result);
        log.info("RiskService.getStudentPlans 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按教师查询干预方案
     */
    public List<InterventionPlan> getTeacherPlans(Integer teacherId) {
        log.info("RiskService.getTeacherPlans 事件流: 进入, teacherId=" + teacherId);
        List<InterventionPlan> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.riskTeacherPlans(teacherId);
        List<InterventionPlan> cached = redisUtil.getCache(cacheKey, new TypeReference<List<InterventionPlan>>() {});
        if (cached != null) {
            log.info("RiskService.getTeacherPlans 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = planMapper.findByTeacherId(teacherId);
        redisUtil.putCache(cacheKey, result);
        log.info("RiskService.getTeacherPlans 事件流: 返回, 结果: " + result);
        return result;
    }
}
