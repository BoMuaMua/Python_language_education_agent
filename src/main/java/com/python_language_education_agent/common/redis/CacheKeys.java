package com.python_language_education_agent.common.redis;

/**
 * 缓存键统一定义
 * <p>
 * 所有模块的缓存键前缀与生成方法集中在此，避免键名散落各处造成混乱。
 * 键规范：模块:资源:标识，例如 course:detail:3、event:replay:{sessionId}。
 */
public final class CacheKeys {

    private CacheKeys() {
    }

    // ==================== 模块前缀（用于按模块整体废弃） ====================

    /** 课程模块前缀 */
    public static final String COURSE_PREFIX = "course:";
    /** 题库模块前缀 */
    public static final String QUESTION_PREFIX = "question:";
    /** 练习模块前缀 */
    public static final String PRACTICE_PREFIX = "practice:";
    /** 事件模块前缀 */
    public static final String EVENT_PREFIX = "event:";
    /** 会话模块前缀 */
    public static final String SESSION_PREFIX = "session:";
    /** 风险模块前缀 */
    public static final String RISK_PREFIX = "risk:";
    /** 沙箱模块前缀 */
    public static final String SANDBOX_PREFIX = "sandbox:";
    /** LLM 模块前缀 */
    public static final String LLM_PREFIX = "llm:";

    // ==================== 课程模块 ====================

    /** 课程列表（全部章节） */
    public static final String COURSE_LIST = "course:list";
    /** 章节（chap）列表 */
    public static final String CHAP_LIST = "course:chapList";
    /** 课程树 */
    public static final String COURSE_TREE = "course:tree";

    /** 课程（章节记录）详情 */
    public static String courseDetail(Integer sectionId) {
        return "course:detail:" + sectionId;
    }

    /** 某课程下的章节列表 */
    public static String courseSections(Integer courseId) {
        return "course:section:" + courseId;
    }

    /** 章节（chap）详情 */
    public static String chapDetail(Integer chapId) {
        return "course:chap:" + chapId;
    }

    // ==================== 题库模块 ====================

    /** 题目详情 */
    public static String questionDetail(Integer questionId) {
        return "question:detail:" + questionId;
    }

    /** 题目列表：按章节 */
    public static String questionListBySection(Integer sectionId) {
        return "question:list:s:" + sectionId;
    }

    /** 题目列表：按难度 */
    public static String questionListByDifficulty(Integer difficulty) {
        return "question:list:d:" + difficulty;
    }

    /** 题目列表：按 chap */
    public static String questionListByChap(Integer chapId) {
        return "question:list:c:" + chapId;
    }

    /** 题目列表：全部 */
    public static final String QUESTION_LIST_ALL = "question:list:all";

    /** 题目总数 */
    public static final String QUESTION_COUNT = "question:count";

    /** 题目提示 */
    public static String questionTips(Integer questionId, Integer tipLevel) {
        return "question:tips:" + questionId + ":" + tipLevel;
    }

    // ==================== 练习模块 ====================

    /** 练习详情 */
    public static String practiceDetail(Integer practiceId) {
        return "practice:detail:" + practiceId;
    }

    /** 练习列表：按创建者与状态 */
    public static String practiceList(Integer questionSetter, Integer status) {
        return "practice:list:s:" + questionSetter + ":st:" + status;
    }

    /** 练习题目列表 */
    public static String practiceQuestions(Integer practiceId) {
        return "practice:questions:" + practiceId;
    }

    /** 练习报告：按用户与练习 */
    public static String practiceReport(Integer userId, Integer practiceId) {
        return "practice:report:" + userId + ":" + practiceId;
    }

    // ==================== 会话模块 ====================

    /** 会话详情 */
    public static String sessionDetail(String sessionId) {
        return "session:detail:" + sessionId;
    }

    /** 用户会话列表 */
    public static String sessionUser(Integer userId) {
        return "session:user:" + userId;
    }

    /** 用户活跃会话列表 */
    public static String sessionActive(Integer userId) {
        return "session:active:" + userId;
    }

    // ==================== 事件模块 ====================

    /** 事件详情 */
    public static String eventDetail(Integer eventId) {
        return "event:detail:" + eventId;
    }

    /** 会话事件回放 */
    public static String eventReplay(String sessionId) {
        return "event:replay:" + sessionId;
    }

    /** 用户事件列表 */
    public static String eventUser(Integer userId) {
        return "event:user:" + userId;
    }

    /** 按类型的事件列表 */
    public static String eventType(String eventType) {
        return "event:type:" + eventType;
    }

    /** 会话事件统计 */
    public static String eventStats(String sessionId) {
        return "event:stats:" + sessionId;
    }

    /** 当前用户事件统计 */
    public static String eventStatsMe(Integer userId) {
        return "event:stats:me:" + userId;
    }

    /** 最近事件（含 limit） */
    public static String eventRecent(String sessionId, Integer limit) {
        return "event:recent:" + sessionId + ":" + limit;
    }

    /** 最近事件前缀（用于按会话废弃全部 limit 变体） */
    public static String eventRecentPrefix(String sessionId) {
        return "event:recent:" + sessionId + ":";
    }

    // ==================== 风险模块 ====================

    /** 风险评估结果 */
    public static String riskAssess(Integer studentId) {
        return "risk:assess:" + studentId;
    }

    /** 干预计划详情 */
    public static String riskPlan(Integer planId) {
        return "risk:plan:" + planId;
    }

    /** 计划下的风险清单 */
    public static String riskPlanRisks(Integer planId) {
        return "risk:planRisks:" + planId;
    }

    /** 学生风险清单 */
    public static String riskStudentRisks(Integer studentId) {
        return "risk:studentRisks:" + studentId;
    }

    /** 学生干预计划列表 */
    public static String riskStudentPlans(Integer studentId) {
        return "risk:studentPlans:" + studentId;
    }

    /** 教师干预计划列表 */
    public static String riskTeacherPlans(Integer teacherId) {
        return "risk:teacherPlans:" + teacherId;
    }

    // ==================== 沙箱模块 ====================

    /** 运行记录详情 */
    public static String sandboxRun(Integer runId) {
        return "sandbox:run:" + runId;
    }

    /** 会话运行记录 */
    public static String sandboxSession(String sessionId) {
        return "sandbox:session:" + sessionId;
    }

    /** 用户运行记录 */
    public static String sandboxUser(Integer userId) {
        return "sandbox:user:" + userId;
    }

    /** 语法单元讲解 */
    public static String sandboxUnit(Integer unitId) {
        return "sandbox:unit:" + unitId;
    }

    /** 语法单元列表 */
    public static final String SANDBOX_UNITS = "sandbox:units";

    /** 微任务验收结果（按单元与代码哈希） */
    public static String sandboxVerify(Integer unitId, String codeHash) {
        return "sandbox:verify:" + unitId + ":" + codeHash;
    }

    // ==================== LLM 模块 ====================

    /** LLM 回复缓存（按提示词哈希） */
    public static String llmCache(String promptHash) {
        return "llm:cache:" + promptHash;
    }
}
