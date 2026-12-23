package com.python_language_education_agent.event.service;

import com.python_language_education_agent.event.entity.AgentRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 多智能体注册表（≥9 个专用智能体）
 */
@Component
@Slf4j
public class AgentRegistry {

    /**
     * 智能体信息内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentInfo {
        /** 智能体唯一标识 */
        private String agentId;
        /** 智能体中文名称 */
        private String name;
        /** 智能体角色 */
        private AgentRole role;
        /** 智能体能力描述 */
        private String capability;
        /** 优先级（数字越小优先级越高） */
        private int priority;
    }

    /** 智能体注册表（agentId -> AgentInfo） */
    private final Map<String, AgentInfo> registry = new ConcurrentHashMap<>();

    /**
     * 初始化注册所有智能体
     */
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("AgentRegistry.init 事件流: 进入");

        // 注册 11 个智能体（≥9 个要求）
        register(new AgentInfo("plan_agent", "规划智能体", AgentRole.PLAN, "负责学习路径规划与任务分解", 1));
        register(new AgentInfo("execute_agent", "执行智能体", AgentRole.EXECUTE, "负责执行具体学习任务", 2));
        register(new AgentInfo("reveal_agent", "揭示智能体", AgentRole.REVEAL, "负责揭示学习成果与反馈", 3));
        register(new AgentInfo("tutor_agent", "导师智能体", AgentRole.TUTOR, "负责一对一辅导答疑", 4));
        register(new AgentInfo("evaluate_agent", "评估智能体", AgentRole.EVALUATE, "负责学习成效评估与代码审查", 5));
        register(new AgentInfo("event_stream_agent", "事件流智能体", AgentRole.EVENT_STREAM, "负责事件流采集与监控", 6));
        register(new AgentInfo("risk_score_agent", "风险评分智能体", AgentRole.RISK_SCORE, "负责学习风险评估与预警", 7));
        register(new AgentInfo("insight_agent", "洞察智能体", AgentRole.INSIGHT, "负责学情洞察与数据分析", 8));
        register(new AgentInfo("intervention_agent", "干预智能体", AgentRole.INTERVENTION_PLAN, "负责制定干预方案", 9));
        register(new AgentInfo("security_agent", "安全审计智能体", AgentRole.NON_MAIN, "负责安全审计与合规检查", 10));
        register(new AgentInfo("review_agent", "代码评审智能体", AgentRole.NON_MAIN, "负责代码质量评审", 11));

        log.info("AgentRegistry.init 事件流: 返回, 结果: 已注册 " + registry.size() + " 个智能体");
    }

    /**
     * 注册单个智能体
     */
    private void register(AgentInfo info) {
        registry.put(info.getAgentId(), info);
    }

    /**
     * 获取所有智能体列表
     */
    public List<AgentInfo> listAgents() {
        log.info("AgentRegistry.listAgents 事件流: 进入");
        List<AgentInfo> result; // 事件流日志临时变量
        result = new ArrayList<>(registry.values());
        log.info("AgentRegistry.listAgents 事件流: 返回, 结果: 共 " + result.size() + " 个");
        return result;
    }

    /**
     * 按 agentId 获取智能体
     */
    public AgentInfo getAgent(String agentId) {
        log.info("AgentRegistry.getAgent 事件流: 进入, agentId=" + agentId);
        AgentInfo result; // 事件流日志临时变量
        result = registry.get(agentId);
        log.info("AgentRegistry.getAgent 事件流: 返回, 结果: " + (result != null ? result.getName() : "null"));
        return result;
    }

    /**
     * 按角色获取智能体列表
     */
    public List<AgentInfo> getAgentsByRole(AgentRole role) {
        log.info("AgentRegistry.getAgentsByRole 事件流: 进入, role=" + role);
        List<AgentInfo> result; // 事件流日志临时变量
        result = registry.values().stream()
                .filter(a -> a.getRole() == role)
                .collect(Collectors.toList());
        log.info("AgentRegistry.getAgentsByRole 事件流: 返回, 结果: 共 " + result.size() + " 个");
        return result;
    }

    /**
     * 获取智能体总数
     */
    public int getAgentCount() {
        log.info("AgentRegistry.getAgentCount 事件流: 进入");
        int result; // 事件流日志临时变量
        result = registry.size();
        log.info("AgentRegistry.getAgentCount 事件流: 返回, 结果: " + result);
        return result;
    }
}
