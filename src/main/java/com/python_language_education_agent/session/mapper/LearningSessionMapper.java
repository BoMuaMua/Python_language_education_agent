package com.python_language_education_agent.session.mapper;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.session.entity.LearningSession;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 学习会话数据访问 (gaarason ORM)
 */
@Repository
@Slf4j
public class LearningSessionMapper {

    private final LearningSessionModel model;

    public LearningSessionMapper(LearningSessionModel model) {
        this.model = model;
    }

    /**
     * 按会话号查找
     */
    public LearningSession findBySessionId(String sessionId) {
        log.info("LearningSessionMapper.findBySessionId 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        Record<LearningSession, String> record = model.find(sessionId);
        result = record != null ? record.toObject() : null;
        log.info("LearningSessionMapper.findBySessionId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户 ID 查找所有会话
     */
    public List<LearningSession> findByUserId(Integer userId) {
        log.info("LearningSessionMapper.findByUserId 事件流: 进入, userId=" + userId);
        List<LearningSession> result; // 事件流日志临时变量
        RecordList<LearningSession, String> records = model.newQuery()
                .where("user_id", userId)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("LearningSessionMapper.findByUserId 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("LearningSessionMapper.findByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户 ID 和状态查找
     */
    public List<LearningSession> findByUserIdAndStatus(Integer userId, Integer status) {
        log.info("LearningSessionMapper.findByUserIdAndStatus 事件流: 进入, userId=" + userId + ", status=" + status);
        List<LearningSession> result; // 事件流日志临时变量
        RecordList<LearningSession, String> records = model.newQuery()
                .where("user_id", userId)
                .where("status", status)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
            log.info("LearningSessionMapper.findByUserIdAndStatus 事件流: 返回, 结果: " + result);
            return result;
        }
        result = records.toObjectList();
        log.info("LearningSessionMapper.findByUserIdAndStatus 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入会话，返回生成的会话号
     */
    public String insert(LearningSession session) {
        log.info("LearningSessionMapper.insert 事件流: 进入, session=" + session);
        String result; // 事件流日志临时变量
        // 生成 UUID 作为会话号
        if (session.getSessionId() == null || session.getSessionId().isBlank()) {
            session.setSessionId(UUID.randomUUID().toString());
        }
        session.setStartTime(LocalDateTime.now());
        session.setLastActiveTime(LocalDateTime.now());
        if (session.getCurrentLevel() == null) {
            session.setCurrentLevel(1);
        }
        if (session.getFailCount() == null) {
            session.setFailCount(0);
        }
        if (session.getHelpCount() == null) {
            session.setHelpCount(0);
        }
        if (session.getStatus() == null) {
            session.setStatus(0);
        }

        Record<LearningSession, String> record = model.create(session);
        result = record.getEntity().getSessionId();
        log.info("LearningSessionMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新会话（按主键）
     */
    public int update(LearningSession session) {
        log.info("LearningSessionMapper.update 事件流: 进入, session=" + session);
        int result; // 事件流日志临时变量
        session.setLastActiveTime(LocalDateTime.now());
        Record<LearningSession, String> record = model.update(session);
        result = record != null ? 1 : 0;
        log.info("LearningSessionMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 增加失败计数
     */
    public int incrementFailCount(String sessionId) {
        log.info("LearningSessionMapper.incrementFailCount 事件流: 进入, sessionId=" + sessionId);
        int result; // 事件流日志临时变量
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setFailCount((session.getFailCount() != null ? session.getFailCount() : 0) + 1);
            result = update(session);
            log.info("LearningSessionMapper.incrementFailCount 事件流: 返回, 结果: " + result);
            return result;
        }
        result = 0;
        log.info("LearningSessionMapper.incrementFailCount 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 重置失败计数
     */
    public int resetFailCount(String sessionId) {
        log.info("LearningSessionMapper.resetFailCount 事件流: 进入, sessionId=" + sessionId);
        int result; // 事件流日志临时变量
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setFailCount(0);
            result = update(session);
            log.info("LearningSessionMapper.resetFailCount 事件流: 返回, 结果: " + result);
            return result;
        }
        result = 0;
        log.info("LearningSessionMapper.resetFailCount 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 增加求助计数
     */
    public int incrementHelpCount(String sessionId) {
        log.info("LearningSessionMapper.incrementHelpCount 事件流: 进入, sessionId=" + sessionId);
        int result; // 事件流日志临时变量
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setHelpCount((session.getHelpCount() != null ? session.getHelpCount() : 0) + 1);
            result = update(session);
            log.info("LearningSessionMapper.incrementHelpCount 事件流: 返回, 结果: " + result);
            return result;
        }
        result = 0;
        log.info("LearningSessionMapper.incrementHelpCount 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新披露等级
     */
    public int updateLevel(String sessionId, Integer level) {
        log.info("LearningSessionMapper.updateLevel 事件流: 进入, sessionId=" + sessionId + ", level=" + level);
        int result; // 事件流日志临时变量
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setCurrentLevel(level);
            result = update(session);
            log.info("LearningSessionMapper.updateLevel 事件流: 返回, 结果: " + result);
            return result;
        }
        result = 0;
        log.info("LearningSessionMapper.updateLevel 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 结束会话
     */
    public int endSession(String sessionId) {
        log.info("LearningSessionMapper.endSession 事件流: 进入, sessionId=" + sessionId);
        int result; // 事件流日志临时变量
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setStatus(1);
            result = update(session);
            log.info("LearningSessionMapper.endSession 事件流: 返回, 结果: " + result);
            return result;
        }
        result = 0;
        log.info("LearningSessionMapper.endSession 事件流: 返回, 结果: " + result);
        return result;
    }
}
