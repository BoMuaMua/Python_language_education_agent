package com.python_language_education_agent.event.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.event.entity.DisclosureExperiment;
import com.python_language_education_agent.event.mapper.DisclosureExperimentMapper;
import com.python_language_education_agent.question.service.QuestionBankService;
import com.python_language_education_agent.session.service.LearningSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 披露策略量化对照实验服务 (E-03)
 * <p>
 * 对照实验设计：同一批题目、同一批学生，分两组执行：
 * - full_disclosure（一次性完整提示）：答题前直接获得全部提示；
 * - progressive_disclosure（渐进式披露）：答题过程中按需逐级披露提示。
 * 通过独立通过率、提示消耗、用时、二次尝试成功率四项指标量化对比两种策略效果。
 */
@Service
@Slf4j
public class ExperimentService {

    /** 策略: 一次性完整披露 */
    public static final String STRATEGY_FULL = "full_disclosure";
    /** 策略: 渐进式披露 */
    public static final String STRATEGY_PROGRESSIVE = "progressive_disclosure";

    private final DisclosureExperimentMapper experimentMapper;
    private final QuestionBankService questionBankService;
    private final LearningSessionService learningSessionService;

    public ExperimentService(DisclosureExperimentMapper experimentMapper,
                             QuestionBankService questionBankService,
                             LearningSessionService learningSessionService) {
        this.experimentMapper = experimentMapper;
        this.questionBankService = questionBankService;
        this.learningSessionService = learningSessionService;
    }

    /**
     * 创建对照实验：对每个 (学生, 题目) 组合初始化一条记录（已存在则跳过）
     *
     * @param experimentName 实验名称
     * @param questionIds    题目 ID 列表
     * @param userIds        参与学生 ID 列表
     * @param strategy       披露策略: full_disclosure / progressive_disclosure
     * @return {experimentName, totalRecords, strategy}
     */
    public Map<String, Object> startExperiment(String experimentName, List<Integer> questionIds, List<Integer> userIds, String strategy) {
        log.info("ExperimentService.startExperiment 事件流: 进入, experimentName=" + experimentName + ", questionIds=" + questionIds + ", userIds=" + userIds + ", strategy=" + strategy);
        Map<String, Object> result; // 事件流日志临时变量

        if (experimentName == null || experimentName.isBlank()) {
            throw new BusinessException("实验名称不能为空");
        }
        if (questionIds == null || questionIds.isEmpty()) {
            throw new BusinessException("题目列表不能为空");
        }
        if (userIds == null || userIds.isEmpty()) {
            throw new BusinessException("学生列表不能为空");
        }
        if (!STRATEGY_FULL.equals(strategy) && !STRATEGY_PROGRESSIVE.equals(strategy)) {
            throw new BusinessException("披露策略无效, 只支持 full_disclosure / progressive_disclosure");
        }

        // 校验题目存在性（同时取提示条数备用）
        int validQuestionCount = 0;
        for (Integer questionId : questionIds) {
            if (questionId == null) {
                continue;
            }
            questionBankService.getQuestion(questionId);
            validQuestionCount++;
        }
        if (validQuestionCount == 0) {
            throw new BusinessException("题目列表全部无效");
        }

        // 对每个 (学生, 题目) 组合初始化记录，已存在则跳过
        int created = 0;
        int skipped = 0;
        List<DisclosureExperiment> existing = experimentMapper.findByExperimentName(experimentName);
        Set<String> existingKeys = existing.stream()
                .map(e -> e.getUserId() + "_" + e.getQuestionId() + "_" + e.getStrategy())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        for (Integer userId : userIds) {
            for (Integer questionId : questionIds) {
                if (userId == null || questionId == null) {
                    continue;
                }
                String key = userId + "_" + questionId + "_" + strategy;
                if (existingKeys.contains(key)) {
                    skipped++;
                    continue;
                }
                DisclosureExperiment record = new DisclosureExperiment();
                record.setExperimentName(experimentName);
                record.setStrategy(strategy);
                record.setQuestionId(questionId);
                record.setUserId(userId);
                record.setPassed(0);
                record.setHintConsumed(0);
                record.setTimeSpentSec(0);
                record.setRetrySuccess(0);
                record.setAttemptNo(0);
                record.setCreatedAt(LocalDateTime.now());
                experimentMapper.insert(record);
                created++;
            }
        }

        // 该实验名下总记录数
        long totalRecords = experimentMapper.findByExperimentName(experimentName).size();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("experimentName", experimentName);
        data.put("totalRecords", totalRecords);
        data.put("strategy", strategy);
        data.put("createdCount", created);
        data.put("skippedCount", skipped);
        result = data;
        log.info("ExperimentService.startExperiment 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录一次答题实验数据（插入 disclosure_experiment 表）
     *
     * @param experimentName 实验名称
     * @param userId         学生 ID
     * @param questionId     题目 ID
     * @param strategy       披露策略
     * @param passed         是否通过
     * @param hintConsumed   提示消耗条数
     * @param timeSpentSec   用时(秒)
     * @param retrySuccess   二次尝试是否成功
     * @param attemptNo      尝试序号
     * @return {experimentId, recorded:true}
     */
    public Map<String, Object> recordAttempt(String experimentName, Integer userId, Integer questionId, String strategy,
                                             boolean passed, int hintConsumed, int timeSpentSec,
                                             boolean retrySuccess, int attemptNo) {
        log.info("ExperimentService.recordAttempt 事件流: 进入, experimentName=" + experimentName + ", userId=" + userId
                + ", questionId=" + questionId + ", strategy=" + strategy + ", passed=" + passed
                + ", hintConsumed=" + hintConsumed + ", timeSpentSec=" + timeSpentSec
                + ", retrySuccess=" + retrySuccess + ", attemptNo=" + attemptNo);
        Map<String, Object> result; // 事件流日志临时变量

        if (experimentName == null || experimentName.isBlank()) {
            throw new BusinessException("实验名称不能为空");
        }
        if (userId == null) {
            throw new BusinessException("学生 ID 不能为空");
        }
        if (questionId == null) {
            throw new BusinessException("题目 ID 不能为空");
        }
        if (!STRATEGY_FULL.equals(strategy) && !STRATEGY_PROGRESSIVE.equals(strategy)) {
            throw new BusinessException("披露策略无效, 只支持 full_disclosure / progressive_disclosure");
        }

        // 校验实验已创建
        List<DisclosureExperiment> existing = experimentMapper.findByExperimentName(experimentName);
        if (existing == null || existing.isEmpty()) {
            throw new BusinessException("实验不存在, 请先调用 startExperiment 创建实验");
        }

        DisclosureExperiment record = new DisclosureExperiment();
        record.setExperimentName(experimentName);
        record.setStrategy(strategy);
        record.setQuestionId(questionId);
        record.setUserId(userId);
        record.setPassed(passed ? 1 : 0);
        record.setHintConsumed(hintConsumed);
        record.setTimeSpentSec(timeSpentSec);
        record.setRetrySuccess(retrySuccess ? 1 : 0);
        record.setAttemptNo(attemptNo);
        record.setCreatedAt(LocalDateTime.now());

        Integer experimentId = experimentMapper.insert(record);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("experimentId", experimentId);
        data.put("recorded", true);
        result = data;
        log.info("ExperimentService.recordAttempt 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 生成对照实验报告：按 strategy 分组计算指标并自动分析结论
     *
     * @param experimentName 实验名称
     * @return {experimentName, fullDisclosure:{...}, progressiveDisclosure:{...}, comparison:{...}}
     */
    public Map<String, Object> getComparisonReport(String experimentName) {
        log.info("ExperimentService.getComparisonReport 事件流: 进入, experimentName=" + experimentName);
        Map<String, Object> result; // 事件流日志临时变量

        if (experimentName == null || experimentName.isBlank()) {
            throw new BusinessException("实验名称不能为空");
        }

        List<DisclosureExperiment> all = experimentMapper.findByExperimentName(experimentName);
        if (all == null || all.isEmpty()) {
            throw new BusinessException(404, "实验不存在或无记录");
        }

        // 按策略分组
        Map<String, List<DisclosureExperiment>> grouped = all.stream()
                .collect(Collectors.groupingBy(DisclosureExperiment::getStrategy, LinkedHashMap::new, Collectors.toList()));

        List<DisclosureExperiment> fullList = grouped.getOrDefault(STRATEGY_FULL, new ArrayList<>());
        List<DisclosureExperiment> progressiveList = grouped.getOrDefault(STRATEGY_PROGRESSIVE, new ArrayList<>());

        Map<String, Object> fullMetrics = computeMetrics(fullList);
        Map<String, Object> progressiveMetrics = computeMetrics(progressiveList);

        // 对比分析
        Map<String, Object> comparison = new LinkedHashMap<>();
        double passRateDiff = round2((Double) progressiveMetrics.get("independentPassRate") - (Double) fullMetrics.get("independentPassRate"));
        double hintDiff = round2((Double) progressiveMetrics.get("avgHintConsumed") - (Double) fullMetrics.get("avgHintConsumed"));
        double timeDiff = round2((Double) progressiveMetrics.get("avgTimeSpentSec") - (Double) fullMetrics.get("avgTimeSpentSec"));
        double retryDiff = round2((Double) progressiveMetrics.get("retrySuccessRate") - (Double) fullMetrics.get("retrySuccessRate"));

        comparison.put("passRateDiff", passRateDiff);
        comparison.put("hintDiff", hintDiff);
        comparison.put("timeDiff", timeDiff);
        comparison.put("retryDiff", retryDiff);
        comparison.put("conclusion", buildConclusion(passRateDiff, hintDiff, timeDiff, retryDiff,
                (Double) progressiveMetrics.get("retrySuccessRate"), (Double) fullMetrics.get("retrySuccessRate")));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("experimentName", experimentName);
        data.put("fullDisclosure", fullMetrics);
        data.put("progressiveDisclosure", progressiveMetrics);
        data.put("comparison", comparison);
        result = data;
        log.info("ExperimentService.getComparisonReport 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 列出所有实验（按 experiment_name 去重）
     *
     * @return [{name, strategies, recordCount, createdAt}, ...]
     */
    public List<Map<String, Object>> getExperimentList() {
        log.info("ExperimentService.getExperimentList 事件流: 进入");
        List<Map<String, Object>> result; // 事件流日志临时变量

        List<DisclosureExperiment> all = experimentMapper.findAll();
        // 按 experiment_name 分组
        Map<String, List<DisclosureExperiment>> grouped = all.stream()
                .collect(Collectors.groupingBy(DisclosureExperiment::getExperimentName, LinkedHashMap::new, Collectors.toList()));

        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<String, List<DisclosureExperiment>> entry : grouped.entrySet()) {
            List<DisclosureExperiment> records = entry.getValue();
            // 策略集合
            List<String> strategies = records.stream()
                    .map(DisclosureExperiment::getStrategy)
                    .distinct()
                    .collect(Collectors.toList());
            // 最早创建时间
            LocalDateTime earliest = records.stream()
                    .map(DisclosureExperiment::getCreatedAt)
                    .filter(t -> t != null)
                    .min(LocalDateTime::compareTo)
                    .orElse(null);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", entry.getKey());
            item.put("strategies", strategies);
            item.put("recordCount", records.size());
            item.put("createdAt", earliest);
            list.add(item);
        }
        result = list;
        log.info("ExperimentService.getExperimentList 事件流: 返回, 结果: 共 " + result.size() + " 个实验");
        return result;
    }

    /**
     * 计算一组记录的各项指标
     */
    private Map<String, Object> computeMetrics(List<DisclosureExperiment> records) {
        Map<String, Object> metrics = new LinkedHashMap<>();
        int total = records.size();
        metrics.put("totalRecords", total);

        if (total == 0) {
            metrics.put("independentPassRate", 0.0);
            metrics.put("avgHintConsumed", 0.0);
            metrics.put("avgTimeSpentSec", 0.0);
            metrics.put("retrySuccessRate", 0.0);
            metrics.put("distinctStudents", 0);
            metrics.put("distinctQuestions", 0);
            return metrics;
        }

        // 独立通过率 = 首次通过数(passed=1) / 总记录数
        long passedCount = records.stream().filter(r -> r.getPassed() != null && r.getPassed() == 1).count();
        double passRate = round2((double) passedCount / total * 100);

        // 平均提示消耗
        double avgHint = round2(records.stream().mapToInt(r -> r.getHintConsumed() != null ? r.getHintConsumed() : 0).average().orElse(0));

        // 平均用时
        double avgTime = round2(records.stream().mapToInt(r -> r.getTimeSpentSec() != null ? r.getTimeSpentSec() : 0).average().orElse(0));

        // 二次尝试成功率 = retrySuccess=1 的记录数 / 有二次尝试(attemptNo>1)的记录数
        long retryTotal = records.stream().filter(r -> r.getAttemptNo() != null && r.getAttemptNo() > 1).count();
        long retrySuccessCount = records.stream()
                .filter(r -> r.getAttemptNo() != null && r.getAttemptNo() > 1 && r.getRetrySuccess() != null && r.getRetrySuccess() == 1)
                .count();
        double retryRate = retryTotal > 0 ? round2((double) retrySuccessCount / retryTotal * 100) : 0.0;

        // 参与学生数 / 题目数
        long distinctStudents = records.stream().map(DisclosureExperiment::getUserId).distinct().count();
        long distinctQuestions = records.stream().map(DisclosureExperiment::getQuestionId).distinct().count();

        metrics.put("independentPassRate", passRate);
        metrics.put("avgHintConsumed", avgHint);
        metrics.put("avgTimeSpentSec", avgTime);
        metrics.put("retrySuccessRate", retryRate);
        metrics.put("distinctStudents", distinctStudents);
        metrics.put("distinctQuestions", distinctQuestions);
        return metrics;
    }

    /**
     * 自动生成结论
     */
    private String buildConclusion(double passRateDiff, double hintDiff, double timeDiff, double retryDiff,
                                   double progressiveRetryRate, double fullRetryRate) {
        String passWord = passRateDiff > 1 ? "高" : (passRateDiff < -1 ? "低" : "持平");
        String hintWord = hintDiff > 0.5 ? "多" : (hintDiff < -0.5 ? "少" : "持平");
        String timeWord = timeDiff > 5 ? "长" : (timeDiff < -5 ? "短" : "持平");
        String retryWord = retryDiff > 1 ? "高" : (retryDiff < -1 ? "低" : "持平");

        return String.format("渐进式披露通过率%s%s个百分点, 提示消耗%s%.2f条, 平均用时%s%.2f秒, 二次尝试成功率%s%.2f%%",
                passWord, String.format("%.2f", Math.abs(passRateDiff)),
                hintWord, Math.abs(hintDiff),
                timeWord, Math.abs(timeDiff),
                retryWord, Math.abs(retryDiff));
    }

    /**
     * 保留两位小数
     */
    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
