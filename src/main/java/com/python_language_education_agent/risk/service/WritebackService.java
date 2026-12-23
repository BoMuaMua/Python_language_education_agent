package com.python_language_education_agent.risk.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.practice.mapper.AnsweringSituationMapper;
import com.python_language_education_agent.risk.entity.InterventionWriteback;
import com.python_language_education_agent.risk.mapper.InterventionWritebackMapper;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.service.LearningSessionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 双环回写与效果验证服务
 * <p>
 * 教师创建干预策略回写 → 应用回写到学生下次会话 → 干预完成后记录效果数据
 * → 教师查看干预前后对比表。
 */
@Service
@Slf4j
public class WritebackService {

    private final InterventionWritebackMapper writebackMapper;
    private final RiskService riskService;
    private final LearningSessionService learningSessionService;
    private final AnsweringSituationMapper answeringSituationMapper;

    public WritebackService(InterventionWritebackMapper writebackMapper,
                            RiskService riskService,
                            LearningSessionService learningSessionService,
                            AnsweringSituationMapper answeringSituationMapper) {
        this.writebackMapper = writebackMapper;
        this.riskService = riskService;
        this.learningSessionService = learningSessionService;
        this.answeringSituationMapper = answeringSituationMapper;
    }

    /**
     * 教师创建干预回写记录
     */
    public Result<Map<String, Object>> createWriteback(Integer studentId, Integer teacherId, String strategyAdjust,
                                                        Integer startLevelOverride, Integer checkpointBonus) {
        log.info("WritebackService.createWriteback 事件流: 进入, studentId=" + studentId + ", teacherId=" + teacherId
                + ", strategyAdjust=" + strategyAdjust + ", startLevelOverride=" + startLevelOverride
                + ", checkpointBonus=" + checkpointBonus);
        Result<Map<String, Object>> result; // 事件流日志临时变量

        if (studentId == null || studentId <= 0) {
            throw new BusinessException("学生 ID 无效");
        }

        // 计算 beforeRiskScore: 调 RiskService.assessRisk 取 riskScore (totalScore)
        Map<String, Object> riskResult = riskService.assessRisk(studentId);
        BigDecimal beforeRiskScore = BigDecimal.ZERO;
        if (riskResult != null && riskResult.get("totalScore") != null) {
            beforeRiskScore = new BigDecimal(String.valueOf(riskResult.get("totalScore")));
        }

        // 计算 beforePassRate: 查 answering_situations 表 is_correct=1 的比例
        long totalCount = answeringSituationMapper.countByUserId(studentId);
        long correctCount = answeringSituationMapper.countCorrectByUserId(studentId);
        BigDecimal beforePassRate = BigDecimal.ZERO;
        if (totalCount > 0) {
            beforePassRate = new BigDecimal(correctCount)
                    .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // 插入 intervention_writeback (applied=0)
        InterventionWriteback writeback = new InterventionWriteback();
        writeback.setStudentId(studentId);
        writeback.setTeacherId(teacherId);
        writeback.setBeforeRiskScore(beforeRiskScore);
        writeback.setBeforePassRate(beforePassRate);
        writeback.setStrategyAdjust(strategyAdjust);
        writeback.setStartLevelOverride(startLevelOverride);
        writeback.setCheckpointBonus(checkpointBonus);
        writeback.setApplied(0);
        writeback.setCreatedAt(LocalDateTime.now());
        Integer writebackId = writebackMapper.insert(writeback);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("writebackId", writebackId);
        data.put("beforeRiskScore", beforeRiskScore);
        data.put("beforePassRate", beforePassRate);
        data.put("strategyAdjust", strategyAdjust);

        result = Result.success(data);
        log.info("WritebackService.createWriteback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 将干预策略应用到学生下次会话
     */
    public Result<Map<String, Object>> applyWriteback(Integer writebackId) {
        log.info("WritebackService.applyWriteback 事件流: 进入, writebackId=" + writebackId);
        Result<Map<String, Object>> result; // 事件流日志临时变量

        InterventionWriteback writeback = writebackMapper.findByWritebackId(writebackId);
        if (writeback == null) {
            throw new BusinessException("回写记录不存在");
        }

        // 如果有 startLevelOverride 不为 null，调 LearningSessionService.updateLevel 降低起始等级
        if (writeback.getStartLevelOverride() != null) {
            LearningSession session = learningSessionService.resolveActiveSession(writeback.getStudentId());
            if (session != null) {
                learningSessionService.updateLevel(session.getSessionId(), writeback.getStartLevelOverride());
                log.info("WritebackService.applyWriteback 事件流: 已调整学生起始等级, sessionId="
                        + session.getSessionId() + ", startLevelOverride=" + writeback.getStartLevelOverride());
            }
        }

        // 标记 applied=1, applied_at=now
        if (writeback.getApplied() != null && writeback.getApplied() == 0) {
            writebackMapper.updateApplied(writebackId);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("writebackId", writebackId);
        data.put("applied", true);
        data.put("startLevelOverride", writeback.getStartLevelOverride());
        data.put("strategyAdjust", writeback.getStrategyAdjust());

        result = Result.success(data);
        log.info("WritebackService.applyWriteback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 干预完成后记录效果数据
     */
    public Result<Map<String, Object>> completeWriteback(Integer writebackId, BigDecimal afterRiskScore, BigDecimal afterPassRate) {
        log.info("WritebackService.completeWriteback 事件流: 进入, writebackId=" + writebackId
                + ", afterRiskScore=" + afterRiskScore + ", afterPassRate=" + afterPassRate);
        Result<Map<String, Object>> result; // 事件流日志临时变量

        InterventionWriteback writeback = writebackMapper.findByWritebackId(writebackId);
        if (writeback == null) {
            throw new BusinessException("回写记录不存在");
        }

        // 更新 afterRiskScore/afterPassRate
        writebackMapper.updateEffect(writebackId, afterRiskScore, afterPassRate);

        // 计算变化量
        BigDecimal beforeRiskScore = writeback.getBeforeRiskScore() != null ? writeback.getBeforeRiskScore() : BigDecimal.ZERO;
        BigDecimal beforePassRate = writeback.getBeforePassRate() != null ? writeback.getBeforePassRate() : BigDecimal.ZERO;
        BigDecimal riskScoreChange = afterRiskScore.subtract(beforeRiskScore);
        BigDecimal passRateChange = afterPassRate.subtract(beforePassRate);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("writebackId", writebackId);
        data.put("beforeRiskScore", beforeRiskScore);
        data.put("afterRiskScore", afterRiskScore);
        data.put("beforePassRate", beforePassRate);
        data.put("afterPassRate", afterPassRate);
        data.put("riskScoreChange", riskScoreChange);
        data.put("passRateChange", passRateChange);

        result = Result.success(data);
        log.info("WritebackService.completeWriteback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取学生回写历史
     */
    public Map<String, Object> getStudentWritebackHistory(Integer studentId) {
        log.info("WritebackService.getStudentWritebackHistory 事件流: 进入, studentId=" + studentId);
        Map<String, Object> result; // 事件流日志临时变量

        List<InterventionWriteback> writebacks = writebackMapper.findByStudentId(studentId);
        List<Map<String, Object>> records = new ArrayList<>();
        for (InterventionWriteback w : writebacks) {
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("writebackId", w.getWritebackId());
            record.put("beforeRiskScore", w.getBeforeRiskScore());
            record.put("afterRiskScore", w.getAfterRiskScore());
            record.put("beforePassRate", w.getBeforePassRate());
            record.put("afterPassRate", w.getAfterPassRate());
            record.put("strategyAdjust", w.getStrategyAdjust());
            record.put("applied", w.getApplied());
            record.put("createdAt", w.getCreatedAt());
            records.add(record);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("studentId", studentId);
        data.put("records", records);

        result = data;
        log.info("WritebackService.getStudentWritebackHistory 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 教师查看所有干预前后对比表
     */
    public Map<String, Object> getComparisonTable(Integer teacherId) {
        log.info("WritebackService.getComparisonTable 事件流: 进入, teacherId=" + teacherId);
        Map<String, Object> result; // 事件流日志临时变量

        List<InterventionWriteback> writebacks;
        if (teacherId != null && teacherId > 0) {
            writebacks = writebackMapper.findByTeacherId(teacherId);
        } else {
            writebacks = writebackMapper.findAll();
        }

        List<Map<String, Object>> records = new ArrayList<>();
        BigDecimal sumRiskChange = BigDecimal.ZERO;
        BigDecimal sumPassRateChange = BigDecimal.ZERO;
        int improvedCount = 0;
        int totalRecords = writebacks.size();

        for (InterventionWriteback w : writebacks) {
            BigDecimal beforeRisk = w.getBeforeRiskScore() != null ? w.getBeforeRiskScore() : BigDecimal.ZERO;
            BigDecimal afterRisk = w.getAfterRiskScore() != null ? w.getAfterRiskScore() : BigDecimal.ZERO;
            BigDecimal beforeRate = w.getBeforePassRate() != null ? w.getBeforePassRate() : BigDecimal.ZERO;
            BigDecimal afterRate = w.getAfterPassRate() != null ? w.getAfterPassRate() : BigDecimal.ZERO;

            BigDecimal riskChange = afterRisk.subtract(beforeRisk);
            BigDecimal passRateChange = afterRate.subtract(beforeRate);

            sumRiskChange = sumRiskChange.add(riskChange);
            sumPassRateChange = sumPassRateChange.add(passRateChange);

            // 风险降低(riskChange < 0)或通过率提升(passRateChange > 0)算改善
            if (riskChange.compareTo(BigDecimal.ZERO) < 0 || passRateChange.compareTo(BigDecimal.ZERO) > 0) {
                improvedCount++;
            }

            Map<String, Object> record = new LinkedHashMap<>();
            record.put("writebackId", w.getWritebackId());
            record.put("studentId", w.getStudentId());
            record.put("beforeRiskScore", beforeRisk);
            record.put("afterRiskScore", afterRisk);
            record.put("riskChange", riskChange);
            record.put("beforePassRate", beforeRate);
            record.put("afterPassRate", afterRate);
            record.put("passRateChange", passRateChange);
            record.put("strategyAdjust", w.getStrategyAdjust());
            record.put("applied", w.getApplied());
            records.add(record);
        }

        BigDecimal avgRiskChange = totalRecords > 0 ? sumRiskChange.divide(new BigDecimal(totalRecords), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal avgPassRateChange = totalRecords > 0 ? sumPassRateChange.divide(new BigDecimal(totalRecords), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal improvedRate = totalRecords > 0 ? new BigDecimal(improvedCount)
                .divide(new BigDecimal(totalRecords), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRecords", totalRecords);
        summary.put("avgRiskChange", avgRiskChange);
        summary.put("avgPassRateChange", avgPassRateChange);
        summary.put("improvedCount", improvedCount);
        summary.put("improvedRate", improvedRate);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("records", records);
        data.put("summary", summary);

        result = data;
        log.info("WritebackService.getComparisonTable 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取学生未应用回写的建议
     */
    public Map<String, Object> getStudentWritebackAdvice(Integer studentId) {
        log.info("WritebackService.getStudentWritebackAdvice 事件流: 进入, studentId=" + studentId);
        Map<String, Object> result; // 事件流日志临时变量

        List<InterventionWriteback> unapplied = writebackMapper.findUnappliedByStudent(studentId);

        Map<String, Object> data = new LinkedHashMap<>();
        if (unapplied != null && !unapplied.isEmpty()) {
            InterventionWriteback latest = unapplied.get(0);
            Map<String, Object> advice = new LinkedHashMap<>();
            advice.put("startLevelOverride", latest.getStartLevelOverride());
            advice.put("checkpointBonus", latest.getCheckpointBonus());
            advice.put("strategyAdjust", latest.getStrategyAdjust());

            data.put("hasUnapplied", true);
            data.put("advice", advice);
        } else {
            data.put("hasUnapplied", false);
        }

        result = data;
        log.info("WritebackService.getStudentWritebackAdvice 事件流: 返回, 结果: " + result);
        return result;
    }
}
