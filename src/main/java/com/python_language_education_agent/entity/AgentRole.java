package com.python_language_education_agent.entity;

// 主链路环节标识枚举(Eventlog.agentRole取值收敛: 内环五环节 + 外环教师干预侧)
public enum AgentRole {
    NON_MAIN(0, "非主链路"),
    // 内环: 学生侧主链路五环节
    PLAN(1, "规划者"),
    EXECUTE(2, "执行者"),
    REVEAL(3, "披露者"),
    TUTOR(4, "导师"),
    EVALUATE(5, "评估者"),
    // 外环: 教师干预侧
    EVENT_STREAM(6, "事件流"),
    RISK_SCORE(7, "风险评分"),
    INSIGHT(8, "学情洞察"),
    INTERVENTION_PLAN(9, "干预方案");

    private final int code;
    private final String label;

    AgentRole(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    // 按code反查枚举(供事件写入/回放时转换)
    public static AgentRole fromCode(int code) {
        for (AgentRole r : values()) {
            if (r.code == code) {
                return r;
            }
        }
        return NON_MAIN;
    }
}
