package com.python_language_education_agent.event.entity;

// 事件类型枚举(Eventlog.eventType取值收敛: 主链路五环节 + 教师干预侧)
public enum EventType {
    // 主链路(内环): 规划者/执行者/披露者/导师/评估者
    PLAN("规划"),
    EXECUTE("执行"),
    REVEAL("披露"),
    TUTOR("导师"),
    EVALUATE("评估"),
    // 教师干预侧(外环)
    EVENT_STREAM("事件流"),
    RISK_SCORE("风险评分"),
    INSIGHT("学情洞察"),
    INTERVENTION_PLAN("干预方案");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
