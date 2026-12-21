package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.LearningSession;
import com.python_language_education_agent.mapper.LearningSessionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学习会话服务
 */
@Service
public class LearningSessionService {

    private final LearningSessionMapper mapper;

    public LearningSessionService(LearningSessionMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 创建会话
     */
    public LearningSession createSession(Integer userId, Integer courseId, Integer chapId) {
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }

        LearningSession session = new LearningSession();
        session.setUserId(userId);
        session.setCourseId(courseId);
        session.setChapId(chapId);

        mapper.insert(session);
        return mapper.findBySessionId(session.getSessionId());
    }

    /**
     * 获取会话详情
     */
    public LearningSession getSession(String sessionId) {
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        return session;
    }

    /**
     * 获取用户的所有会话
     */
    public List<LearningSession> getUserSessions(Integer userId) {
        return mapper.findByUserId(userId);
    }

    /**
     * 获取用户进行中的会话
     */
    public List<LearningSession> getUserActiveSessions(Integer userId) {
        return mapper.findByUserIdAndStatus(userId, 0);
    }

    /**
     * 更新会话
     */
    public LearningSession updateSession(LearningSession session) {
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
        return existing;
    }

    /**
     * 结束会话
     */
    public void endSession(String sessionId) {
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
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new BusinessException("会话已结束，无法记录");
        }

        mapper.incrementFailCount(sessionId);
        return mapper.findBySessionId(sessionId);
    }

    /**
     * 重置失败计数（成功时调用）
     */
    public LearningSession resetFail(String sessionId) {
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }

        mapper.resetFailCount(sessionId);
        return mapper.findBySessionId(sessionId);
    }

    /**
     * 记录求助
     */
    public LearningSession recordHelp(String sessionId) {
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new BusinessException("会话已结束，无法记录");
        }

        mapper.incrementHelpCount(sessionId);
        return mapper.findBySessionId(sessionId);
    }

    /**
     * 更新披露等级
     */
    public LearningSession updateLevel(String sessionId, Integer level) {
        if (level == null || level < 1 || level > 4) {
            throw new BusinessException("披露等级必须在 1-4 之间");
        }

        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }

        mapper.updateLevel(sessionId, level);
        return mapper.findBySessionId(sessionId);
    }
}
