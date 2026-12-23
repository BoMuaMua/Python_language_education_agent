package com.python_language_education_agent.session.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import com.python_language_education_agent.session.entity.SessionUnitProgress;
import com.python_language_education_agent.session.mapper.SessionUnitProgressMapper;
import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import com.python_language_education_agent.sandbox.mapper.SyntaxUnitMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 单元解锁与进度服务（FR-B-01）
 * <p>
 * 规则：
 * - 单元按 order_index 顺序解锁：第 1 个单元始终解锁；
 *   第 N 个单元需第 N-1 个单元 passed=1 后才解锁。
 * - 通过判定：该单元 micro_tasks 全部验收通过（由 SandboxService.verifyMicroTask 触发 markPassed）。
 * - 提示消耗追踪：hintUsed 记录已消耗提示层级，供 kHintBudget 限制使用。
 * <p>
 * 缓存策略：读接口 cache-aside；写接口精准废弃 sessionUnitProgress 缓存。
 */
@Service
@Slf4j
public class UnitProgressService {

    private final SessionUnitProgressMapper progressMapper;
    private final SyntaxUnitMapper unitMapper;
    private final RedisUtil redisUtil;

    public UnitProgressService(SessionUnitProgressMapper progressMapper, SyntaxUnitMapper unitMapper, RedisUtil redisUtil) {
        this.progressMapper = progressMapper;
        this.unitMapper = unitMapper;
        this.redisUtil = redisUtil;
    }

    /**
     * 获取某会话的单元解锁与进度全览（按 order_index 排序）
     * 返回每个单元：{unitId, unitName, orderIndex, unlocked, status, attemptCount, hintUsed, passed}
     */
    public List<Map<String, Object>> getUnitOverview(Integer sessionId, Integer userId) {
        log.info("UnitProgressService.getUnitOverview 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId);
        List<Map<String, Object>> result; // 事件流日志临时变量
        if (sessionId == null || userId == null) {
            throw new BusinessException("会话ID与用户ID不能为空");
        }
        // 全部语法单元（按顺序）
        List<SyntaxUnit> units = unitMapper.findAll();
        // 该会话的进度记录
        List<SessionUnitProgress> progresses = progressMapper.findBySessionId(sessionId);
        Map<Integer, SessionUnitProgress> progressMap = new HashMap<>();
        for (SessionUnitProgress p : progresses) {
            progressMap.put(p.getUnitId(), p);
        }

        List<Map<String, Object>> overview = new ArrayList<>();
        boolean prevPassed = true; // 第1个单元始终解锁
        for (SyntaxUnit unit : units) {
            SessionUnitProgress p = progressMap.get(unit.getUnitId());
            Map<String, Object> item = new HashMap<>();
            item.put("unitId", unit.getUnitId());
            item.put("unitName", unit.getUnitName());
            item.put("orderIndex", unit.getOrderIndex());
            item.put("unlocked", prevPassed);
            item.put("status", p != null ? p.getStatus() : 0);
            item.put("attemptCount", p != null ? p.getAttemptCount() : 0);
            item.put("hintUsed", p != null ? p.getHintUsed() : 0);
            item.put("passed", p != null && p.getPassed() != null && p.getPassed() == 1);
            overview.add(item);
            // 下一个单元的解锁取决于当前单元是否通过
            prevPassed = p != null && p.getPassed() != null && p.getPassed() == 1;
        }
        result = overview;
        log.info("UnitProgressService.getUnitOverview 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话+单元查找进度记录（不存在返回 null，不创建）
     */
    public SessionUnitProgress findBySessionAndUnit(Integer sessionId, Integer unitId) {
        log.info("UnitProgressService.findBySessionAndUnit 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId);
        SessionUnitProgress result; // 事件流日志临时变量
        result = progressMapper.findBySessionAndUnit(sessionId, unitId);
        log.info("UnitProgressService.findBySessionAndUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 确保某会话在某单元上有进度记录（不存在则创建，状态=学习中）
     * 返回进度记录
     */
    public SessionUnitProgress ensureProgress(Integer sessionId, Integer userId, Integer unitId) {
        log.info("UnitProgressService.ensureProgress 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId + ", unitId=" + unitId);
        SessionUnitProgress result; // 事件流日志临时变量
        if (sessionId == null || userId == null || unitId == null) {
            throw new BusinessException("会话ID、用户ID与单元ID不能为空");
        }
        // 校验单元存在
        SyntaxUnit unit = unitMapper.findByUnitId(unitId);
        if (unit == null) {
            throw new BusinessException(404, "语法单元不存在");
        }
        SessionUnitProgress progress = progressMapper.findBySessionAndUnit(sessionId, unitId);
        if (progress == null) {
            progress = new SessionUnitProgress();
            progress.setSessionId(sessionId);
            progress.setUserId(userId);
            progress.setUnitId(unitId);
            progress.setStatus(1); // 学习中
            progressMapper.insert(progress);
            progress = progressMapper.findBySessionAndUnit(sessionId, unitId);
            log.info("UnitProgressService.ensureProgress 事件流: 新建进度记录");
        }
        result = progress;
        log.info("UnitProgressService.ensureProgress 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 增加尝试次数（代码提交/答题时调用）
     */
    public void incrementAttempt(Integer sessionId, Integer userId, Integer unitId) {
        log.info("UnitProgressService.incrementAttempt 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId);
        SessionUnitProgress progress = ensureProgress(sessionId, userId, unitId);
        progress.setAttemptCount((progress.getAttemptCount() != null ? progress.getAttemptCount() : 0) + 1);
        progressMapper.update(progress);
        evictProgressCache(sessionId);
        log.info("UnitProgressService.incrementAttempt 事件流: 返回");
    }

    /**
     * 记录提示消耗（披露层级提升时调用，hintUsed 取最大已消耗层级）
     */
    public void recordHintUsed(Integer sessionId, Integer userId, Integer unitId, int hintLevel) {
        log.info("UnitProgressService.recordHintUsed 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId + ", hintLevel=" + hintLevel);
        SessionUnitProgress progress = ensureProgress(sessionId, userId, unitId);
        int current = progress.getHintUsed() != null ? progress.getHintUsed() : 0;
        if (hintLevel > current) {
            progress.setHintUsed(hintLevel);
            progressMapper.update(progress);
            evictProgressCache(sessionId);
        }
        log.info("UnitProgressService.recordHintUsed 事件流: 返回");
    }

    /**
     * 标记单元通过（全部微任务验收通过时调用）
     * 通过后下一单元自动解锁（由 getUnitOverview 的 prevPassed 逻辑体现）
     */
    public void markPassed(Integer sessionId, Integer userId, Integer unitId) {
        log.info("UnitProgressService.markPassed 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId);
        SessionUnitProgress progress = ensureProgress(sessionId, userId, unitId);
        if (progress.getPassed() == null || progress.getPassed() == 0) {
            progress.setPassed(1);
            progress.setStatus(2); // 已通过
            progressMapper.update(progress);
            evictProgressCache(sessionId);
            log.info("UnitProgressService.markPassed 事件流: 单元已通过, unitId=" + unitId);
        }
        log.info("UnitProgressService.markPassed 事件流: 返回");
    }

    /**
     * 判断某单元是否已解锁（第1个始终解锁，其余需前一个通过）
     */
    public boolean isUnitUnlocked(Integer sessionId, Integer unitId) {
        log.info("UnitProgressService.isUnitUnlocked 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId);
        boolean result; // 事件流日志临时变量
        List<SyntaxUnit> units = unitMapper.findAll();
        // 按 order_index 排序找到目标单元的位置
        int targetIndex = -1;
        for (int i = 0; i < units.size(); i++) {
            if (units.get(i).getUnitId().equals(unitId)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            throw new BusinessException(404, "语法单元不存在");
        }
        if (targetIndex == 0) {
            result = true; // 第1个单元始终解锁
        } else {
            // 检查前一个单元是否通过
            SyntaxUnit prevUnit = units.get(targetIndex - 1);
            SessionUnitProgress prevProgress = progressMapper.findBySessionAndUnit(sessionId, prevUnit.getUnitId());
            result = prevProgress != null && prevProgress.getPassed() != null && prevProgress.getPassed() == 1;
        }
        log.info("UnitProgressService.isUnitUnlocked 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 废弃进度缓存
     */
    private void evictProgressCache(Integer sessionId) {
        redisUtil.evict(CacheKeys.sessionUnitProgress(sessionId));
    }
}
