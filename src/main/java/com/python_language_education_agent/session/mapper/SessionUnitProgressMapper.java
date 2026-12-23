package com.python_language_education_agent.session.mapper;

import com.python_language_education_agent.session.entity.SessionUnitProgress;
import gaarason.database.contract.eloquent.Record;
import gaarason.database.contract.eloquent.RecordList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 会话-单元进度数据访问（gaarason ORM）
 */
@Repository
@Slf4j
public class SessionUnitProgressMapper {

    private final SessionUnitProgressModel model;

    public SessionUnitProgressMapper(SessionUnitProgressModel model) {
        this.model = model;
    }

    /**
     * 按会话+单元查找进度记录
     */
    public SessionUnitProgress findBySessionAndUnit(Integer sessionId, Integer unitId) {
        log.info("SessionUnitProgressMapper.findBySessionAndUnit 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId);
        SessionUnitProgress result; // 事件流日志临时变量
        RecordList<SessionUnitProgress, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .where("unit_id", unitId)
                .get();
        if (records == null || records.isEmpty()) {
            result = null;
        } else {
            result = records.get(0).toObject();
        }
        log.info("SessionUnitProgressMapper.findBySessionAndUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话查找全部单元进度
     */
    public List<SessionUnitProgress> findBySessionId(Integer sessionId) {
        log.info("SessionUnitProgressMapper.findBySessionId 事件流: 进入, sessionId=" + sessionId);
        List<SessionUnitProgress> result; // 事件流日志临时变量
        RecordList<SessionUnitProgress, Integer> records = model.newQuery()
                .where("session_id", sessionId)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
        } else {
            result = records.toObjectList();
        }
        log.info("SessionUnitProgressMapper.findBySessionId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户查找全部单元进度（跨会话）
     */
    public List<SessionUnitProgress> findByUserId(Integer userId) {
        log.info("SessionUnitProgressMapper.findByUserId 事件流: 进入, userId=" + userId);
        List<SessionUnitProgress> result; // 事件流日志临时变量
        RecordList<SessionUnitProgress, Integer> records = model.newQuery()
                .where("user_id", userId)
                .get();
        if (records == null || records.isEmpty()) {
            result = Collections.emptyList();
        } else {
            result = records.toObjectList();
        }
        log.info("SessionUnitProgressMapper.findByUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 插入进度记录，返回主键
     */
    public Integer insert(SessionUnitProgress progress) {
        log.info("SessionUnitProgressMapper.insert 事件流: 进入, progress=" + progress);
        Integer result; // 事件流日志临时变量
        progress.setCreateTime(LocalDateTime.now());
        progress.setUpdateTime(LocalDateTime.now());
        if (progress.getStatus() == null) {
            progress.setStatus(0);
        }
        if (progress.getAttemptCount() == null) {
            progress.setAttemptCount(0);
        }
        if (progress.getHintUsed() == null) {
            progress.setHintUsed(0);
        }
        if (progress.getPassed() == null) {
            progress.setPassed(0);
        }
        Record<SessionUnitProgress, Integer> record = model.create(progress);
        result = record.getEntity().getProgressId();
        log.info("SessionUnitProgressMapper.insert 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新进度记录（按主键）
     */
    public int update(SessionUnitProgress progress) {
        log.info("SessionUnitProgressMapper.update 事件流: 进入, progress=" + progress);
        int result; // 事件流日志临时变量
        progress.setUpdateTime(LocalDateTime.now());
        Record<SessionUnitProgress, Integer> record = model.update(progress);
        result = record != null ? 1 : 0;
        log.info("SessionUnitProgressMapper.update 事件流: 返回, 结果: " + result);
        return result;
    }
}
