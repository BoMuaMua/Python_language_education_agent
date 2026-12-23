package com.python_language_education_agent.event.service;

import com.python_language_education_agent.event.entity.AgentRole;
import com.python_language_education_agent.llm.service.LlmService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 多智能体并行调度服务
 */
@Service
@Slf4j
public class ParallelAgentService {

    private final AgentRegistry agentRegistry;
    private final DualQueueService dualQueueService;
    private final LlmService llmService;

    /** 任务类型到智能体ID的映射 */
    private static final Map<String, String> TASK_TYPE_AGENT_MAP = new HashMap<>();

    static {
        TASK_TYPE_AGENT_MAP.put("plan", "plan_agent");
        TASK_TYPE_AGENT_MAP.put("execute", "execute_agent");
        TASK_TYPE_AGENT_MAP.put("review", "review_agent");
        TASK_TYPE_AGENT_MAP.put("security", "security_agent");
        TASK_TYPE_AGENT_MAP.put("evaluate", "evaluate_agent");
        TASK_TYPE_AGENT_MAP.put("risk", "risk_score_agent");
        TASK_TYPE_AGENT_MAP.put("insight", "insight_agent");
        TASK_TYPE_AGENT_MAP.put("intervene", "intervention_agent");
        TASK_TYPE_AGENT_MAP.put("tutor", "tutor_agent");
    }

    public ParallelAgentService(AgentRegistry agentRegistry, DualQueueService dualQueueService, LlmService llmService) {
        this.agentRegistry = agentRegistry;
        this.dualQueueService = dualQueueService;
        this.llmService = llmService;
    }

    /**
     * 分发单个任务到对应智能体
     *
     * @param userId   用户ID
     * @param taskType 任务类型
     * @param payload  任务载荷
     * @return 分发结果
     */
    public Map<String, Object> dispatchTask(Integer userId, String taskType, String payload) {
        log.info("ParallelAgentService.dispatchTask 事件流: 进入, userId=" + userId + ", taskType=" + taskType);
        Map<String, Object> result; // 事件流日志临时变量

        // 查找对应智能体
        String agentId = TASK_TYPE_AGENT_MAP.get(taskType);
        if (agentId == null) {
            log.warn("ParallelAgentService.dispatchTask 未知任务类型: " + taskType);
            result = Map.of("error", "未知任务类型: " + taskType);
            log.info("ParallelAgentService.dispatchTask 事件流: 返回, 结果: " + result);
            return result;
        }

        AgentRegistry.AgentInfo agent = agentRegistry.getAgent(agentId);
        if (agent == null) {
            log.warn("ParallelAgentService.dispatchTask 智能体未找到: " + agentId);
            result = Map.of("error", "智能体未找到: " + agentId);
            log.info("ParallelAgentService.dispatchTask 事件流: 返回, 结果: " + result);
            return result;
        }

        // 根据用户角色决定队列类型（学生=student，教师/管理员=teacher）
        String queueType = determineQueueType(userId);

        // 入队处理
        String requestId = dualQueueService.enqueue(queueType, userId, taskType, payload);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("requestId", requestId);
        data.put("agentId", agentId);
        data.put("agentName", agent.getName());
        data.put("queued", true);

        result = data;
        log.info("ParallelAgentService.dispatchTask 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 并行执行多个任务
     *
     * @param userId    用户ID
     * @param taskTypes 任务类型列表
     * @param payload   任务载荷
     * @return 并行执行结果
     */
    public Map<String, Object> parallelExecute(Integer userId, List<String> taskTypes, String payload) {
        log.info("ParallelAgentService.parallelExecute 事件流: 进入, userId=" + userId + ", taskTypes=" + taskTypes);
        Map<String, Object> result; // 事件流日志临时变量

        long startTime = System.currentTimeMillis();
        String queueType = determineQueueType(userId);

        // 使用 CompletableFuture 并行分发
        List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();

        for (String taskType : taskTypes) {
            CompletableFuture<Map<String, Object>> future = CompletableFuture.supplyAsync(() -> {
                Map<String, Object> taskResult = new LinkedHashMap<>();
                taskResult.put("taskType", taskType);

                String agentId = TASK_TYPE_AGENT_MAP.get(taskType);
                taskResult.put("agentId", agentId);

                AgentRegistry.AgentInfo agent = agentRegistry.getAgent(agentId);
                taskResult.put("agentName", agent != null ? agent.getName() : "未知");

                try {
                    // 入队
                    String requestId = dualQueueService.enqueue(queueType, userId, taskType, payload);
                    taskResult.put("requestId", requestId);
                    taskResult.put("status", "queued");
                    taskResult.put("result", "任务已入队");
                } catch (Exception e) {
                    log.error("ParallelAgentService.parallelExecute 任务分发失败: " + e.getMessage(), e);
                    taskResult.put("status", "failed");
                    taskResult.put("result", e.getMessage());
                }

                return taskResult;
            });

            futures.add(future);
        }

        // 等待全部完成
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

        try {
            allFutures.get(30, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("ParallelAgentService.parallelExecute 等待超时或出错: " + e.getMessage(), e);
        }

        // 收集结果
        List<Map<String, Object>> results = new ArrayList<>();
        for (CompletableFuture<Map<String, Object>> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                log.error("ParallelAgentService.parallelExecute 获取结果失败: " + e.getMessage(), e);
                results.add(Map.of("status", "error", "result", e.getMessage()));
            }
        }

        long totalMs = System.currentTimeMillis() - startTime;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("results", results);
        data.put("totalMs", totalMs);
        data.put("parallelism", taskTypes.size());

        result = data;
        log.info("ParallelAgentService.parallelExecute 事件流: 返回, 结果: 共 " + results.size() + " 个任务, 耗时 " + totalMs + "ms");
        return result;
    }

    /**
     * 根据用户ID决定队列类型
     * 这里简化处理：userId > 1000 为教师/管理员，否则为学生
     * 实际应从 UserContext 获取角色信息
     */
    private String determineQueueType(Integer userId) {
        log.info("ParallelAgentService.determineQueueType 事件流: 进入, userId=" + userId);
        String result; // 事件流日志临时变量
        if (userId != null && userId > 1000) {
            result = "teacher";
        } else {
            result = "student";
        }
        log.info("ParallelAgentService.determineQueueType 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取支持的任务类型列表
     */
    public List<String> getSupportedTaskTypes() {
        log.info("ParallelAgentService.getSupportedTaskTypes 事件流: 进入");
        List<String> result; // 事件流日志临时变量
        result = new ArrayList<>(TASK_TYPE_AGENT_MAP.keySet());
        log.info("ParallelAgentService.getSupportedTaskTypes 事件流: 返回, 结果: " + result);
        return result;
    }
}
