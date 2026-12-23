package com.python_language_education_agent.session.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.mapper.LearningSessionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学习会话服务
 * <p>
 * 缓存策略：读接口 cache-aside（先查 Redis，未命中查 MySQL 后写入）；
 * 写接口操作 MySQL 成功后精准废弃会话相关缓存，防止脏数据。
 */
@Service
@Slf4j
public class LearningSessionService {

    private final LearningSessionMapper mapper;
    private final RedisUtil redisUtil;

    public LearningSessionService(LearningSessionMapper mapper, RedisUtil redisUtil) {
        this.mapper = mapper;
        this.redisUtil = redisUtil;
    }

    /**
     * 自动定位当前用户的活跃会话：
     * 取该用户最新一条进行中(status=0)的会话；若无则自动创建一条新会话。
     * 供所有需要会话上下文的接口使用，避免前端传入 sessionId。
     */
    public LearningSession resolveActiveSession(Integer userId) {
        log.info("LearningSessionService.resolveActiveSession 事件流: 进入, userId=" + userId);
        LearningSession result; // 事件流日志临时变量
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        List<LearningSession> actives = mapper.findByUserIdAndStatus(userId, 0);
        if (actives != null && !actives.isEmpty()) {
            // 取最新一条(按 startTime 降序)
            result = actives.stream()
                    .max((a, b) -> {
                        if (a.getStartTime() == null && b.getStartTime() == null) return 0;
                        if (a.getStartTime() == null) return -1;
                        if (b.getStartTime() == null) return 1;
                        return a.getStartTime().compareTo(b.getStartTime());
                    })
                    .get();
        } else {
            result = createSession(userId, null);
        }
        log.info("LearningSessionService.resolveActiveSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建会话
     */
    public LearningSession createSession(Integer userId, Integer courseId) {
        log.info("LearningSessionService.createSession 事件流: 进入, userId=" + userId + ", courseId=" + courseId);
        LearningSession result; // 事件流日志临时变量
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }

        LearningSession session = new LearningSession();
        session.setUserId(userId);
        session.setCourseId(courseId);

        mapper.insert(session);
        result = mapper.findBySessionId(session.getSessionId());
        // 写操作：精准废弃该用户的会话列表缓存，防止脏数据
        redisUtil.evict(CacheKeys.sessionUser(userId));
        redisUtil.evict(CacheKeys.sessionActive(userId));
        // 跨模块：会话变化是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(userId));
        log.info("LearningSessionService.createSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取会话详情
     */
    public LearningSession getSession(Integer sessionId) {
        log.info("LearningSessionService.getSession 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sessionDetail(sessionId);
        LearningSession cached = redisUtil.getCache(cacheKey, LearningSession.class);
        if (cached != null) {
            log.info("LearningSessionService.getSession 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        redisUtil.putCache(cacheKey, session);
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
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sessionUser(userId);
        List<LearningSession> cached = redisUtil.getCache(cacheKey, new TypeReference<List<LearningSession>>() {});
        if (cached != null) {
            log.info("LearningSessionService.getUserSessions 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = mapper.findByUserId(userId);
        redisUtil.putCache(cacheKey, result);
        log.info("LearningSessionService.getUserSessions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取用户进行中的会话
     */
    public List<LearningSession> getUserActiveSessions(Integer userId) {
        log.info("LearningSessionService.getUserActiveSessions 事件流: 进入, userId=" + userId);
        List<LearningSession> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sessionActive(userId);
        List<LearningSession> cached = redisUtil.getCache(cacheKey, new TypeReference<List<LearningSession>>() {});
        if (cached != null) {
            log.info("LearningSessionService.getUserActiveSessions 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = mapper.findByUserIdAndStatus(userId, 0);
        redisUtil.putCache(cacheKey, result);
        log.info("LearningSessionService.getUserActiveSessions 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新会话
     */
    public LearningSession updateSession(LearningSession session) {
        log.info("LearningSessionService.updateSession 事件流: 进入, session=" + session);
        LearningSession result; // 事件流日志临时变量
        if (session.getSessionId() == null) {
            throw new BusinessException("会话 ID 不能为空");
        }

        LearningSession existing = mapper.findBySessionId(session.getSessionId());
        if (existing == null) {
            throw new BusinessException(404, "会话不存在");
        }

        // 更新字段
        if (session.getCourseId() != null) existing.setCourseId(session.getCourseId());
        if (session.getCurrentLevel() != null) existing.setCurrentLevel(session.getCurrentLevel());

        mapper.update(existing);
        // 写操作：废弃该会话详情与用户会话列表缓存，再回填最新详情，防止脏数据
        redisUtil.evict(CacheKeys.sessionDetail(existing.getSessionId()));
        redisUtil.evict(CacheKeys.sessionUser(existing.getUserId()));
        redisUtil.evict(CacheKeys.sessionActive(existing.getUserId()));
        // 跨模块：会话变化是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(existing.getUserId()));
        redisUtil.putCache(CacheKeys.sessionDetail(existing.getSessionId()), existing);
        result = existing;
        log.info("LearningSessionService.updateSession 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 结束会话
     */
    public void endSession(Integer sessionId) {
        log.info("LearningSessionService.endSession 事件流: 进入, sessionId=" + sessionId);
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new BusinessException("会话已结束");
        }
        mapper.endSession(sessionId);
        // 写操作：废弃该会话详情与用户会话列表缓存，防止脏数据
        redisUtil.evict(CacheKeys.sessionDetail(sessionId));
        redisUtil.evict(CacheKeys.sessionUser(session.getUserId()));
        redisUtil.evict(CacheKeys.sessionActive(session.getUserId()));
        // 跨模块：会话变化是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(session.getUserId()));
    }

    /**
     * 记录失败
     */
    public LearningSession recordFail(Integer sessionId) {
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
        LearningSession updated = mapper.findBySessionId(sessionId);
        // FR-B-02 自动升级：每失败 2 次自动升 1 级披露层级，封顶 L4，不跳级
        int failCount = updated.getFailCount() != null ? updated.getFailCount() : 0;
        int currentLevel = updated.getCurrentLevel() != null ? updated.getCurrentLevel() : 1;
        if (failCount > 0 && failCount % 2 == 0 && currentLevel < 4) {
            int newLevel = currentLevel + 1;
            mapper.updateLevel(sessionId, newLevel);
            updated = mapper.findBySessionId(sessionId);
            log.info("LearningSessionService.recordFail 事件流: 自动升级, failCount=" + failCount + ", 层级 " + currentLevel + " -> " + newLevel);
        }
        result = updated;
        // 写操作：废弃该会话详情与用户会话列表缓存，再回填最新详情，防止脏数据
        redisUtil.evict(CacheKeys.sessionDetail(sessionId));
        redisUtil.evict(CacheKeys.sessionUser(result.getUserId()));
        redisUtil.evict(CacheKeys.sessionActive(result.getUserId()));
        // 跨模块：失败次数是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(result.getUserId()));
        redisUtil.putCache(CacheKeys.sessionDetail(sessionId), result);
        log.info("LearningSessionService.recordFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 重置失败计数（成功时调用）
     */
    public LearningSession resetFail(Integer sessionId) {
        log.info("LearningSessionService.resetFail 事件流: 进入, sessionId=" + sessionId);
        LearningSession result; // 事件流日志临时变量
        LearningSession session = mapper.findBySessionId(sessionId);
        if (session == null) {
            throw new BusinessException(404, "会话不存在");
        }

        mapper.resetFailCount(sessionId);
        // FR-B-02：独立通过/判题通过时，披露层级回落 L1
        mapper.updateLevel(sessionId, 1);
        result = mapper.findBySessionId(sessionId);
        log.info("LearningSessionService.resetFail 事件流: 判题通过, 层级回落 L1");
        // 写操作：废弃该会话详情与用户会话列表缓存，再回填最新详情，防止脏数据
        redisUtil.evict(CacheKeys.sessionDetail(sessionId));
        redisUtil.evict(CacheKeys.sessionUser(result.getUserId()));
        redisUtil.evict(CacheKeys.sessionActive(result.getUserId()));
        // 跨模块：失败次数是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(result.getUserId()));
        redisUtil.putCache(CacheKeys.sessionDetail(sessionId), result);
        log.info("LearningSessionService.resetFail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录求助
     */
    public LearningSession recordHelp(Integer sessionId) {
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
        LearningSession updated = mapper.findBySessionId(sessionId);
        // FR-B-02 自动升级：每求助 1 次升 1 级披露层级，封顶 L4，不跳级
        int currentLevel = updated.getCurrentLevel() != null ? updated.getCurrentLevel() : 1;
        if (currentLevel < 4) {
            int newLevel = currentLevel + 1;
            mapper.updateLevel(sessionId, newLevel);
            updated = mapper.findBySessionId(sessionId);
            log.info("LearningSessionService.recordHelp 事件流: 自动升级, 层级 " + currentLevel + " -> " + newLevel);
        }
        result = updated;
        // 写操作：废弃该会话详情与用户会话列表缓存，再回填最新详情，防止脏数据
        redisUtil.evict(CacheKeys.sessionDetail(sessionId));
        redisUtil.evict(CacheKeys.sessionUser(result.getUserId()));
        redisUtil.evict(CacheKeys.sessionActive(result.getUserId()));
        // 跨模块：求助次数是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(result.getUserId()));
        redisUtil.putCache(CacheKeys.sessionDetail(sessionId), result);
        log.info("LearningSessionService.recordHelp 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新披露等级
     */
    public LearningSession updateLevel(Integer sessionId, Integer level) {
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
        // 写操作：废弃该会话详情与用户会话列表缓存，再回填最新详情，防止脏数据
        redisUtil.evict(CacheKeys.sessionDetail(sessionId));
        redisUtil.evict(CacheKeys.sessionUser(result.getUserId()));
        redisUtil.evict(CacheKeys.sessionActive(result.getUserId()));
        // 跨模块：披露等级是风险评分依据，废弃该学生的风险评估缓存，防止脏数据
        redisUtil.evict(CacheKeys.riskAssess(result.getUserId()));
        redisUtil.putCache(CacheKeys.sessionDetail(sessionId), result);
        log.info("LearningSessionService.updateLevel 事件流: 返回, 结果: " + result);
        return result;
    }
}
