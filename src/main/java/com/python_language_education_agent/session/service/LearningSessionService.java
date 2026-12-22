package com.python_language_education_agent.session.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.mapper.LearningSessionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学习会话服务
 */
@Service
@Slf4j
public class LearningSessionService {

    private final LearningSessionMapper mapper;

    public LearningSessionService(LearningSessionMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 创建会话
     */
    public LearningSession createSession(Integer userId, Integer courseId, Integer chapId) {
        log.info("LearningSessionService.createSession 事件流: 进入, userId=" + userId + ", courseId=" + courseId + ", chapId=" + chapId);
        LearningSession result; // 事件流日志临时变量
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }

        LearningSession session = new LearningSession();
        session.setUserId(userId);
        session.setCourseId(courseId);
        session.setChapId(chapId);

        mapper.insert(session);
        result = mapper.findBySessionId(session.getSessionId());
        log.info("LearningSessionService.createSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取会话详情
     */
    public LearningSession getSession(String sessionId) {
        log.info("LearningSessionService.getSession 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        result = session;
        log.info("LearningSessionService.getSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取用户的所有会话
     */
    public List<LearningSession> getUserSessions(Integer userId) {
        log.info("LearningSessionService.getUserSessions 事件流: 进入, userId=" + userId);
        List<LearningSession> result; // 事件流日志临时变量
        result = mapper.findByUserId(userId);
        log.info("LearningSessionService.getUserSessions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取用户进行中的会话
     */
    public List<LearningSession> getUserActiveSessions(Integer userId) {
        log.info("LearningSessionService.getUserActiveSessions 事件流: 进入, userId=" + userId);
        List<LearningSession> result; // 事件流日志临时变量
        result = mapper.findByUserIdAndStatus(userId, 0);
        log.info("LearningSessionService.getUserActiveSessions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新会话
     */
    public LearningSession updateSession(LearningSession session) {
        log.info("LearningSessionService.updateSession 事件流: 进入, session=" + session);
        LearningSession result; // 事件流日志临时变量
        if (session.getSessionId() == null || session.getSessionId().isBlank()) {
            throw new BusinessException("会话 ID 不能为空");
        }

        LearningSession existing = mapper.findBySessionId(session.getSessionId());
        if (existing == null) {
            throw new BusinessException(404, "会话不存在");
        }

        // 更新字段
        if (session.getCourseId() != null) existing.setCourseId(session.getCourseId());
        if (session.getChapId() != null) existing.setChapId(session.getChapId());
        if (session.getCurrentLevel() != null) existing.setCurrentLevel(session.getCurrentLevel());

        mapper.update(existing);
        result = existing;
        log.info("LearningSessionService.updateSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 结束会话
     */
    public void endSession(String sessionId) {
        log.info("LearningSessionService.endSession 事件流: 进入, sessionId=" + sessionId);
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new BusinessException("会话已结束");
        }
        mapper.endSession(sessionId);
    }

    /**
     * 记录失败
     */
    public LearningSession recordFail(String sessionId) {
        log.info("LearningSessionService.recordFail 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new BusinessException("会话已结束，无法记录");
        }

        mapper.incrementFailCount(sessionId);
        result = mapper.findBySessionId(sessionId);
        log.info("LearningSessionService.recordFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 重置失败计数（成功时调用）
     */
    public LearningSession resetFail(String sessionId) {
        log.info("LearningSessionService.resetFail 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }

        mapper.resetFailCount(sessionId);
        result = mapper.findBySessionId(sessionId);
        log.info("LearningSessionService.resetFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录求助
     */
    public LearningSession recordHelp(String sessionId) {
        log.info("LearningSessionService.recordHelp 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new BusinessException("会话已结束，无法记录");
        }

        mapper.incrementHelpCount(sessionId);
        result = mapper.findBySessionId(sessionId);
        log.info("LearningSessionService.recordHelp 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新披露等级
     */
    public LearningSession updateLevel(String sessionId, Integer level) {
        log.info("LearningSessionService.updateLevel 事件流: 进入, sessionId=" + sessionId + ", level=" + level);
        LearningSession result; // 事件流日志临时变量
        if (level == null || level < 1 || level > 4) {
            throw new BusinessException("披露等级必须在 1-4 之间");
        }

        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }

        mapper.updateLevel(sessionId, level);
        result = mapper.findBySessionId(sessionId);
        log.info("LearningSessionService.updateLevel 事件流: 返回, 结果: " + result);
        return result;
    }
}
