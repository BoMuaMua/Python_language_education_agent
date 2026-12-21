package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.LearningSession;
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
public class LearningSessionMapper {

    private final LearningSessionModel model;

    public LearningSessionMapper(LearningSessionModel model) {
        this.model = model;
    }

    /**
     * 按会话号查找
     */
    public LearningSession findBySessionId(String sessionId) {
        Record<LearningSession, String> record = model.find(sessionId);
        return record != null ? record.toObject() : null;
    }

    /**
     * 按用户 ID 查找所有会话
     */
    public List<LearningSession> findByUserId(Integer userId) {
        RecordList<LearningSession, String> records = model.newQuery()
                .where("user_id", userId)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 按用户 ID 和状态查找
     */
    public List<LearningSession> findByUserIdAndStatus(Integer userId, Integer status) {
        RecordList<LearningSession, String> records = model.newQuery()
                .where("user_id", userId)
                .where("status", status)
                .get();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        return records.toObjectList();
    }

    /**
     * 插入会话，返回生成的会话号
     */
    public String insert(LearningSession session) {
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
        return record.getEntity().getSessionId();
    }

    /**
     * 更新会话（按主键）
     */
    public int update(LearningSession session) {
        session.setLastActiveTime(LocalDateTime.now());
        Record<LearningSession, String> record = model.update(session);
        return record != null ? 1 : 0;
    }

    /**
     * 增加失败计数
     */
    public int incrementFailCount(String sessionId) {
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setFailCount((session.getFailCount() != null ? session.getFailCount() : 0) + 1);
            return update(session);
        }
        return 0;
    }

    /**
     * 重置失败计数
     */
    public int resetFailCount(String sessionId) {
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setFailCount(0);
            return update(session);
        }
        return 0;
    }

    /**
     * 增加求助计数
     */
    public int incrementHelpCount(String sessionId) {
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setHelpCount((session.getHelpCount() != null ? session.getHelpCount() : 0) + 1);
            return update(session);
        }
        return 0;
    }

    /**
     * 更新披露等级
     */
    public int updateLevel(String sessionId, Integer level) {
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setCurrentLevel(level);
            return update(session);
        }
        return 0;
    }

    /**
     * 结束会话
     */
    public int endSession(String sessionId) {
        LearningSession session = findBySessionId(sessionId);
        if (session != null) {
            session.setStatus(1);
            return update(session);
        }
        return 0;
    }
}
