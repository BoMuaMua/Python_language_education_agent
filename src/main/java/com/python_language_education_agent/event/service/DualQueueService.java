package com.python_language_education_agent.event.service;

import com.python_language_education_agent.event.entity.RequestQueueLog;
import com.python_language_education_agent.event.mapper.RequestQueueLogMapper;
import com.python_language_education_agent.llm.service.LlmService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 双请求队列服务（学生队列与教师队列分离，公平调度）
 */
@Service
@Slf4j
public class DualQueueService {

    /**
     * 队列请求内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QueueRequest {
        /** 请求唯一ID */
        private String requestId;
        /** 队列类型：student/teacher */
        private String queueType;
        /** 用户ID */
        private Integer userId;
        /** 请求类型 */
        private String requestType;
        /** 请求载荷 */
        private String payload;
        /** 入队时间戳 */
        private long enqueuedAt;
    }

    private final RequestQueueLogMapper queueLogMapper;
    private final LlmService llmService;

    /** 学生队列 */
    private final BlockingQueue<QueueRequest> studentQueue = new LinkedBlockingQueue<>();
    /** 教师队列 */
    private final BlockingQueue<QueueRequest> teacherQueue = new LinkedBlockingQueue<>();

    /** 去重缓存：dedupKey -> requestId（5分钟过期） */
    private final Map<String, String> dedupCache = new ConcurrentHashMap<>();
    /** 去重缓存时间戳 */
    private final Map<String, Long> dedupTimestamp = new ConcurrentHashMap<>();
    /** 去重有效期：5分钟 */
    private static final long DEDUP_EXPIRE_MS = 5 * 60 * 1000;

    /** 统计计数器 */
    private final AtomicInteger studentProcessed = new AtomicInteger(0);
    private final AtomicInteger teacherProcessed = new AtomicInteger(0);
    private final AtomicInteger totalWaitMs = new AtomicInteger(0);
    private final AtomicInteger waitCount = new AtomicInteger(0);

    /** 线程池：核心4最大8线程 */
    private ExecutorService executorService;

    /** 调度线程是否运行 */
    private volatile boolean schedulerRunning = true;

    public DualQueueService(RequestQueueLogMapper queueLogMapper, LlmService llmService) {
        this.queueLogMapper = queueLogMapper;
        this.llmService = llmService;
    }

    /**
     * 初始化线程池
     */
    @PostConstruct
    public void init() {
        log.info("DualQueueService.init 事件流: 进入");
        executorService = new ThreadPoolExecutor(
                4, 8, 60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        log.info("DualQueueService.init 事件流: 返回, 结果: 线程池初始化完成");
    }

    /**
     * 销毁时关闭线程池
     */
    @PreDestroy
    public void destroy() {
        log.info("DualQueueService.destroy 事件流: 进入");
        schedulerRunning = false;
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                log.error("DualQueueService.destroy 执行出错: " + e.getMessage(), e);
                executorService.shutdownNow();
            }
        }
        log.info("DualQueueService.destroy 事件流: 返回, 结果: 线程池已关闭");
    }

    /**
     * 计算去重键
     */
    private String computeDedupKey(String queueType, Integer userId, String requestType, String payload) {
        log.info("DualQueueService.computeDedupKey 事件流: 进入");
        String result; // 事件流日志临时变量
        String payloadPrefix = payload != null && payload.length() > 100 ? payload.substring(0, 100) : (payload != null ? payload : "");
        String raw = queueType + ":" + userId + ":" + requestType + ":" + payloadPrefix;
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            result = raw + ":" + hex.toString();
        } catch (Exception e) {
            log.error("DualQueueService.computeDedupKey 执行出错: " + e.getMessage(), e);
            result = raw;
        }
        log.info("DualQueueService.computeDedupKey 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 清理过期去重缓存
     */
    private void cleanExpiredDedup() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, Long>> it = dedupTimestamp.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Long> entry = it.next();
            if (now - entry.getValue() > DEDUP_EXPIRE_MS) {
                String key = entry.getKey();
                it.remove();
                dedupCache.remove(key);
            }
        }
    }

    /**
     * 入队请求（带去重）
     *
     * @param queueType   队列类型：student/teacher
     * @param userId      用户ID
     * @param requestType 请求类型
     * @param payload     请求载荷
     * @return 请求ID（去重后可能返回已有ID）
     */
    public String enqueue(String queueType, Integer userId, String requestType, String payload) {
        log.info("DualQueueService.enqueue 事件流: 进入, queueType=" + queueType + ", userId=" + userId + ", requestType=" + requestType);
        String result; // 事件流日志临时变量

        // 清理过期去重缓存
        cleanExpiredDedup();

        // 计算去重键
        String dedupKey = computeDedupKey(queueType, userId, requestType, payload);

        // 检查是否已存在（5分钟内）
        String existingRequestId = dedupCache.get(dedupKey);
        if (existingRequestId != null) {
            Long timestamp = dedupTimestamp.get(dedupKey);
            if (timestamp != null && System.currentTimeMillis() - timestamp < DEDUP_EXPIRE_MS) {
                log.info("DualQueueService.enqueue 事件流: 返回, 结果: 去重命中, 返回已有ID: " + existingRequestId);
                return existingRequestId;
            }
        }

        // 生成请求ID
        String requestId = UUID.randomUUID().toString().replace("-", "");

        // 创建队列请求
        QueueRequest request = new QueueRequest();
        request.setRequestId(requestId);
        request.setQueueType(queueType);
        request.setUserId(userId);
        request.setRequestType(requestType);
        request.setPayload(payload);
        request.setEnqueuedAt(System.currentTimeMillis());

        // 入队
        BlockingQueue<QueueRequest> queue = "student".equals(queueType) ? studentQueue : teacherQueue;
        queue.offer(request);

        // 写入去重缓存
        dedupCache.put(dedupKey, requestId);
        dedupTimestamp.put(dedupKey, System.currentTimeMillis());

        // 写入数据库日志
        RequestQueueLog logEntity = new RequestQueueLog();
        logEntity.setQueueType(queueType);
        logEntity.setUserId(userId);
        logEntity.setRequestType(requestType);
        logEntity.setDedupKey(dedupKey);
        logEntity.setProcessed(0);
        logEntity.setWaitMs(0);
        logEntity.setCreatedAt(LocalDateTime.now());
        queueLogMapper.insert(logEntity);

        log.info("DualQueueService.enqueue 事件流: 返回, 结果: " + requestId);
        return requestId;
    }

    /**
     * 定时调度线程：从两个队列轮转取请求处理
     */
    @Scheduled(fixedDelay = 100)
    public void scheduleProcess() {
        if (!schedulerRunning) {
            return;
        }

        // 轮转调度：先从学生队列取，再从教师队列取
        boolean hasWork = false;

        QueueRequest studentReq = studentQueue.poll();
        if (studentReq != null) {
            hasWork = true;
            executorService.submit(() -> processRequest(studentReq));
        }

        QueueRequest teacherReq = teacherQueue.poll();
        if (teacherReq != null) {
            hasWork = true;
            executorService.submit(() -> processRequest(teacherReq));
        }

        if (hasWork) {
            log.debug("DualQueueService.scheduleProcess 事件流: 本轮有任务处理");
        }
    }

    /**
     * 处理单个请求
     */
    private void processRequest(QueueRequest request) {
        log.info("DualQueueService.processRequest 事件流: 进入, requestId=" + request.getRequestId());

        long startTime = System.currentTimeMillis();
        String resultContent = null;

        try {
            // 根据请求类型调用对应的 LLM 方法
            String payload = request.getPayload();
            String requestType = request.getRequestType();

            switch (requestType) {
                case "chat":
                    resultContent = llmService.chat(payload);
                    break;
                case "review":
                    resultContent = llmService.reviewCode(payload);
                    break;
                case "analyze":
                    resultContent = llmService.analyzeStudentData(payload);
                    break;
                case "lecture":
                    resultContent = llmService.generateLectureCard(payload);
                    break;
                default:
                    resultContent = llmService.chat(payload);
                    break;
            }

            long waitMs = System.currentTimeMillis() - request.getEnqueuedAt();

            // 更新统计
            if ("student".equals(request.getQueueType())) {
                studentProcessed.incrementAndGet();
            } else {
                teacherProcessed.incrementAndGet();
            }
            totalWaitMs.addAndGet((int) waitMs);
            waitCount.incrementAndGet();

            log.info("DualQueueService.processRequest 事件流: 处理完成, requestId=" + request.getRequestId() + ", waitMs=" + waitMs);

        } catch (Exception e) {
            log.error("DualQueueService.processRequest 执行出错: " + e.getMessage(), e);
        }
    }

    /**
     * 获取队列统计信息
     */
    public Map<String, Object> getQueueStats() {
        log.info("DualQueueService.getQueueStats 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("studentQueueSize", studentQueue.size());
        stats.put("teacherQueueSize", teacherQueue.size());
        stats.put("studentProcessed", studentProcessed.get());
        stats.put("teacherProcessed", teacherProcessed.get());
        stats.put("totalProcessed", studentProcessed.get() + teacherProcessed.get());

        int count = waitCount.get();
        stats.put("avgWaitMs", count > 0 ? (totalWaitMs.get() / count) : 0);

        result = stats;
        log.info("DualQueueService.getQueueStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取最近请求日志
     */
    public List<Map<String, Object>> getRecentRequests(int limit) {
        log.info("DualQueueService.getRecentRequests 事件流: 进入, limit=" + limit);
        List<Map<String, Object>> result; // 事件流日志临时变量

        List<RequestQueueLog> logs = queueLogMapper.findRecent(limit);
        List<Map<String, Object>> list = new ArrayList<>();
        for (RequestQueueLog logEntity : logs) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("reqId", logEntity.getReqId());
            map.put("queueType", logEntity.getQueueType());
            map.put("userId", logEntity.getUserId());
            map.put("requestType", logEntity.getRequestType());
            map.put("dedupKey", logEntity.getDedupKey());
            map.put("processed", logEntity.getProcessed());
            map.put("waitMs", logEntity.getWaitMs());
            map.put("createdAt", logEntity.getCreatedAt());
            list.add(map);
        }

        result = list;
        log.info("DualQueueService.getRecentRequests 事件流: 返回, 结果: 共 " + result.size() + " 条");
        return result;
    }

    /**
     * 获取队列大小
     */
    public int getStudentQueueSize() {
        log.info("DualQueueService.getStudentQueueSize 事件流: 进入");
        int result; // 事件流日志临时变量
        result = studentQueue.size();
        log.info("DualQueueService.getStudentQueueSize 事件流: 返回, 结果: " + result);
        return result;
    }

    public int getTeacherQueueSize() {
        log.info("DualQueueService.getTeacherQueueSize 事件流: 进入");
        int result; // 事件流日志临时变量
        result = teacherQueue.size();
        log.info("DualQueueService.getTeacherQueueSize 事件流: 返回, 结果: " + result);
        return result;
    }
}
