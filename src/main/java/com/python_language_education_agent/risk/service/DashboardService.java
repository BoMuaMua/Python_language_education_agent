package com.python_language_education_agent.risk.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import com.python_language_education_agent.event.service.EventService;
import com.python_language_education_agent.practice.entity.AnsweringSituationOfExercises;
import com.python_language_education_agent.practice.mapper.AnsweringSituationMapper;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.mapper.LearningSessionMapper;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 看板聚合服务（B-05 外环干预侧看板）
 * <p>
 * 聚合错因分布、风险学生排序、干预建议与事件统计，供教师/学生看板使用。
 * 数值统计尽量复用既有服务（RiskService.assessRisk / EventService.userStats），避免重复计算。
 */
@Service
@Slf4j
public class DashboardService {

    /** 风险学生排行缓存过期时间（秒）：评分较重，做短缓存降低重复计算 */
    private static final long RANKING_CACHE_EXPIRE_SECONDS = 300;

    private final AnsweringSituationMapper situationMapper;
    private final RiskService riskService;
    private final LearningSessionMapper sessionMapper;
    private final UserMapper userMapper;
    private final EventService eventService;
    private final RedisUtil redisUtil;

    public DashboardService(AnsweringSituationMapper situationMapper,
                            RiskService riskService,
                            LearningSessionMapper sessionMapper,
                            UserMapper userMapper,
                            EventService eventService,
                            RedisUtil redisUtil) {
        this.situationMapper = situationMapper;
        this.riskService = riskService;
        this.sessionMapper = sessionMapper;
        this.userMapper = userMapper;
        this.eventService = eventService;
        this.redisUtil = redisUtil;
    }

    /**
     * 学生错因分布：按 error_type 分组计数（仅统计 is_correct=0 的错误记录）
     * <p>
     * userId 为 null 时统计全部学生错误记录（教师全局看板）。
     *
     * @param userId 学生 ID（可空）
     * @return {distribution: {errorType: count, ...}, total: int}
     */
    public Map<String, Object> errorTypeDistribution(Integer userId) {
        log.info("DashboardService.errorTypeDistribution 事件流: 进入, userId=" + userId);
        Map<String, Object> result; // 事件流日志临时变量
        // 查出目标范围的全部答题记录（数据量小，内存分组即可）
        List<AnsweringSituationOfExercises> situations;
        if (userId == null) {
            // 教师全局模式：逐学生聚合（学生数量有限）
            situations = new ArrayList<>();
            for (User u : userMapper.findAll()) {
                if (u.getRole() != null && u.getRole() == 1) {
                    situations.addAll(situationMapper.findByUserId(u.getUserId()));
                }
            }
        } else {
            situations = situationMapper.findByUserId(userId);
        }

        // 仅统计错误记录，按 errorType 内存分组计数
        Map<String, Integer> distribution = new LinkedHashMap<>();
        int total = 0;
        for (AnsweringSituationOfExercises s : situations) {
            if (Boolean.TRUE.equals(s.getIsCorrect())) {
                continue;
            }
            total++;
            String errorType = s.getErrorType() == null || s.getErrorType().isBlank() ? "未分类" : s.getErrorType();
            distribution.merge(errorType, 1, Integer::sum);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", userId);
        data.put("distribution", distribution);
        data.put("total", total);
        result = data;
        log.info("DashboardService.errorTypeDistribution 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 风险学生排序：查全部学生（role=1），逐个调 RiskService.assessRisk 取风险分，按风险分降序
     * <p>
     * assessRisk 较重但学生数量有限（约 16 个），整体结果做 Redis 短缓存。
     *
     * @return 风险学生清单，每项 {studentId, studentName, riskLevel, totalScore, failCount, helpCount, currentLevel}
     */
    public List<Map<String, Object>> riskStudentRanking() {
        log.info("DashboardService.riskStudentRanking 事件流: 进入");
        List<Map<String, Object>> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中回源计算后写入缓存
        List<Map<String, Object>> cached = redisUtil.getCache(CacheKeys.RISK_RANKING, new TypeReference<List<Map<String, Object>>>() {});
        if (cached != null) {
            log.info("DashboardService.riskStudentRanking 事件流: 返回, 结果: 缓存命中");
            return cached;
        }

        List<Map<String, Object>> ranking = new ArrayList<>();
        for (User u : userMapper.findAll()) {
            if (u.getRole() == null || u.getRole() != 1) {
                continue;
            }
            Integer studentId = u.getUserId();
            Map<String, Object> risk = riskService.assessRisk(studentId);

            // 汇总该学生全部会话的失败/求助/披露等级
            int failCount = 0;
            int helpCount = 0;
            int currentLevel = 1;
            for (LearningSession s : sessionMapper.findByUserId(studentId)) {
                failCount += s.getFailCount() == null ? 0 : s.getFailCount();
                helpCount += s.getHelpCount() == null ? 0 : s.getHelpCount();
                if (s.getCurrentLevel() != null && s.getCurrentLevel() > currentLevel) {
                    currentLevel = s.getCurrentLevel();
                }
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("studentId", studentId);
            item.put("studentName", u.getName());
            item.put("riskLevel", risk.get("riskLevel"));
            item.put("riskLevelName", risk.get("riskLevelName"));
            item.put("totalScore", risk.get("totalScore"));
            item.put("failCount", failCount);
            item.put("helpCount", helpCount);
            item.put("currentLevel", currentLevel);
            ranking.add(item);
        }

        // 按风险总分降序排序
        ranking.sort(Comparator.comparingInt(
                (Map<String, Object> m) -> toInt(m.get("totalScore"))).reversed());

        redisUtil.putCache(CacheKeys.RISK_RANKING, ranking, RANKING_CACHE_EXPIRE_SECONDS);
        result = ranking;
        log.info("DashboardService.riskStudentRanking 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 学生干预建议：基于风险评估结果 + 错因分布生成规则化建议
     * <p>
     * 规则：
     * - riskLevel>=3：立即人工干预，安排一对一辅导
     * - failCount>=3：失败次数偏多，建议降低任务难度或增加提示层级
     * - 某错因占比>50%：针对该错因给出专项练习建议
     * - currentLevel>=3：披露层级较高，关注学习挫败感
     *
     * @param studentId 学生 ID
     * @return [{suggestion: String, priority: int(1 最高), basedOn: String(依据)}]
     */
    public List<Map<String, Object>> interventionSuggestions(Integer studentId) {
        log.info("DashboardService.interventionSuggestions 事件流: 进入, studentId=" + studentId);
        List<Map<String, Object>> result; // 事件流日志临时变量
        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }

        // 风险评估结果
        Map<String, Object> risk = riskService.assessRisk(studentId);
        int riskLevel = toInt(risk.get("riskLevel"));
        int totalScore = toInt(risk.get("totalScore"));

        // 会话汇总：失败次数与最高披露等级
        int failCount = 0;
        int currentLevel = 1;
        for (LearningSession s : sessionMapper.findByUserId(studentId)) {
            failCount += s.getFailCount() == null ? 0 : s.getFailCount();
            if (s.getCurrentLevel() != null && s.getCurrentLevel() > currentLevel) {
                currentLevel = s.getCurrentLevel();
            }
        }

        // 错因分布
        Map<String, Object> errorDist = errorTypeDistribution(studentId);
        @SuppressWarnings("unchecked")
        Map<String, Integer> distribution = (Map<String, Integer>) errorDist.get("distribution");
        int errorTotal = toInt(errorDist.get("total"));

        List<Map<String, Object>> suggestions = new ArrayList<>();

        // 规则 1：风险等级 >= 3 → 最高优先级人工干预
        if (riskLevel >= 3) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("suggestion", "风险等级为高，建议立即人工干预，安排一对一辅导");
            item.put("priority", 1);
            item.put("basedOn", "风险评分 " + totalScore + " 分，风险等级 " + riskLevel);
            suggestions.add(item);
        }

        // 规则 2：失败次数 >= 3 → 降低难度或提升提示层级
        if (failCount >= 3) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("suggestion", "失败次数偏多，建议降低任务难度或增加提示层级");
            item.put("priority", 2);
            item.put("basedOn", "累计失败 " + failCount + " 次");
            suggestions.add(item);
        }

        // 规则 3：某错因占比 > 50% → 专项练习建议
        if (errorTotal > 0 && distribution != null) {
            for (Map.Entry<String, Integer> e : distribution.entrySet()) {
                double ratio = (double) e.getValue() / errorTotal * 100;
                if (ratio > 50) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("suggestion", "错因 " + e.getKey() + " 占比 " + Math.round(ratio) + "%，建议针对该错因安排专项练习");
                    item.put("priority", 2);
                    item.put("basedOn", "错误记录 " + errorTotal + " 条，其中 " + e.getKey() + " " + e.getValue() + " 条（" + Math.round(ratio) + "%）");
                    suggestions.add(item);
                    break;
                }
            }
        }

        // 规则 4：披露等级 >= 3 → 关注学习挫败感
        if (currentLevel >= 3) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("suggestion", "披露层级较高，建议关注学生学习挫败感，适当降低披露强度");
            item.put("priority", 2);
            item.put("basedOn", "当前最高披露等级 " + currentLevel);
            suggestions.add(item);
        }

        result = suggestions;
        log.info("DashboardService.interventionSuggestions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 完整聚合看板：错因分布 + 风险排序前 5 + 干预建议 + 事件统计
     * <p>
     * 事件统计直接复用 EventService.userStats，保证与事件总线统计一致。
     *
     * @param studentId 学生 ID
     * @return {errorDistribution, riskRanking, suggestions, eventStats}
     */
    public Map<String, Object> fullDashboard(Integer studentId) {
        log.info("DashboardService.fullDashboard 事件流: 进入, studentId=" + studentId);
        Map<String, Object> result; // 事件流日志临时变量
        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }

        // 错因分布
        Map<String, Object> errorDistribution = errorTypeDistribution(studentId);

        // 风险排序取前 5
        List<Map<String, Object>> allRanking = riskStudentRanking();
        List<Map<String, Object>> top5 = allRanking.size() > 5 ? allRanking.subList(0, 5) : allRanking;

        // 干预建议
        List<Map<String, Object>> suggestions = interventionSuggestions(studentId);

        // 事件统计（复用 EventService，保证与事件总线一致）
        Map<String, Object> eventStats = eventService.userStats(studentId);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("studentId", studentId);
        data.put("errorDistribution", errorDistribution);
        data.put("riskRanking", top5);
        data.put("suggestions", suggestions);
        data.put("eventStats", eventStats);
        result = data;
        log.info("DashboardService.fullDashboard 事件流: 返回, 结果: " + result);
        return result;
    }

    /** 安全转 int（缓存反序列化后数值可能为任意 Number） */
    private int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            log.warn("DashboardService.toInt 解析失败: " + value, e);
            return 0;
        }
    }
}
