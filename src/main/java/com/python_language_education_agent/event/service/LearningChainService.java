package com.python_language_education_agent.event.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.event.entity.AgentRole;
import com.python_language_education_agent.event.entity.Eventlog;
import com.python_language_education_agent.event.entity.EventType;
import com.python_language_education_agent.event.mapper.EventlogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 主链路编排服务（五角色串联）：
 * PLAN(规划) → EXECUTE(执行) → REVEAL(披露) → TUTOR(导师) → EVALUATE(评估)
 * <p>
 * 以链路启动时写入的 PLAN 事件 eventId 作为 recordId(链路标识),
 * 后续每一步事件在 payload 注入 recordId、在 description 加 "[链路 recordId=N] " 前缀,
 * 从而支持按链路回放(recordId)、链路一致性校验与教师端流程记录聚合。
 */
@Service
@Slf4j
public class LearningChainService {

    private final EventService eventService;
    private final EventlogMapper eventlogMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 从 event_description 提取 recordId 的正则: "[链路 recordId=N]" */
    private static final Pattern RECORD_ID_PATTERN = Pattern.compile("\\[链路 recordId=(\\d+)\\]");

    /** 链路事件时间格式化 */
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public LearningChainService(EventService eventService, EventlogMapper eventlogMapper) {
        this.eventService = eventService;
        this.eventlogMapper = eventlogMapper;
    }

    /**
     * 启动链路：写一条 PLAN 事件, 返回该 eventId 作为 recordId(链路标识)。
     *
     * @param sessionId       学习会话号
     * @param userId          用户 ID
     * @param taskDescription 任务描述
     * @return recordId(链路标识, 即 PLAN 事件的 eventId)
     */
    public Integer startChain(Integer sessionId, Integer userId, String taskDescription) {
        log.info("LearningChainService.startChain 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId + ", taskDescription=" + taskDescription);
        Integer result; // 事件流日志临时变量
        if (sessionId == null) {
            throw new BusinessException("会话ID不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        if (taskDescription == null || taskDescription.isBlank()) {
            throw new BusinessException("任务描述不能为空");
        }

        // 构造 PLAN 事件 payload(含任务描述), 先不写 recordId(此时尚不知道 eventId)
        Map<String, Object> payloadMap = new LinkedHashMap<>();
        payloadMap.put("taskDescription", taskDescription);
        String payload = toJson(payloadMap);

        // 写 PLAN 事件, agentRole=PLAN
        Integer planEventId = eventService.record(sessionId, userId, EventType.PLAN.name(), AgentRole.PLAN, payload, "链路启动: 规划任务");
        if (planEventId == null) {
            log.error("LearningChainService.startChain 执行出错: PLAN 事件写入失败, sessionId=" + sessionId);
            throw new BusinessException("链路启动失败: 事件写入失败");
        }

        // 把 recordId 回填到 PLAN 事件的 payload 与 description, 保证链路可回放
        // (PLAN 事件本身也带 "[链路 recordId=N] " 前缀, 使 findByRecordId 能查到它)
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("recordId", planEventId);
        enriched.put("taskDescription", taskDescription);
        String enrichedPayload = toJson(enriched);
        Eventlog planEvent = eventlogMapper.findByEventId(planEventId);
        if (planEvent != null) {
            planEvent.setPayload(enrichedPayload);
            planEvent.setEventDescription("[链路 recordId=" + planEventId + "] 链路启动: 规划任务");
            eventlogMapper.update(planEvent);
        }

        result = planEventId;
        log.info("LearningChainService.startChain 事件流: 返回, 结果: recordId=" + result);
        return result;
    }

    /**
     * 记录链路中的一个步骤。
     * stepType 必须是 PLAN/EXECUTE/REVEAL/TUTOR/EVALUATE 之一, 映射到对应 AgentRole。
     * payload 中注入 recordId 字段, description 加 "[链路 recordId=N] " 前缀。
     *
     * @param sessionId   学习会话号
     * @param userId      用户 ID
     * @param recordId    链路标识
     * @param stepType    步骤类型(PLAN/EXECUTE/REVEAL/TUTOR/EVALUATE)
     * @param payload     步骤载荷(JSON 字符串)
     * @param description 步骤描述
     * @return 该步骤事件的 eventId
     */
    public Integer recordStep(Integer sessionId, Integer userId, Integer recordId, String stepType, String payload, String description) {
        log.info("LearningChainService.recordStep 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId + ", recordId=" + recordId + ", stepType=" + stepType);
        Integer result; // 事件流日志临时变量
        if (recordId == null) {
            throw new BusinessException("链路标识(recordId)不能为空");
        }
        if (stepType == null || stepType.isBlank()) {
            throw new BusinessException("步骤类型(stepType)不能为空");
        }

        // 校验 stepType 合法性并映射到 AgentRole / EventType
        EventType eventType;
        AgentRole agentRole;
        try {
            eventType = EventType.valueOf(stepType);
        } catch (IllegalArgumentException e) {
            log.error("LearningChainService.recordStep 执行出错: " + e.getMessage(), e);
            throw new BusinessException("未知步骤类型: " + stepType);
        }
        // stepType 必须属于主链路五环节之一
        switch (eventType) {
            case PLAN:
                agentRole = AgentRole.PLAN;
                break;
            case EXECUTE:
                agentRole = AgentRole.EXECUTE;
                break;
            case REVEAL:
                agentRole = AgentRole.REVEAL;
                break;
            case TUTOR:
                agentRole = AgentRole.TUTOR;
                break;
            case EVALUATE:
                agentRole = AgentRole.EVALUATE;
                break;
            default:
                log.error("LearningChainService.recordStep 执行出错: stepType 非主链路环节, stepType=" + stepType);
                throw new BusinessException("步骤类型必须为主链路环节之一(PLAN/EXECUTE/REVEAL/TUTOR/EVALUATE): " + stepType);
        }

        // payload 注入 recordId(保证按链路回放时 payload 也含链路标识)
        String finalPayload = injectRecordId(payload, recordId);
        // description 加链路前缀
        String prefixedDescription = "[链路 recordId=" + recordId + "] " + (description == null ? "" : description);

        result = eventService.record(sessionId, userId, eventType.name(), agentRole, finalPayload, prefixedDescription);
        log.info("LearningChainService.recordStep 事件流: 返回, 结果: eventId=" + result);
        return result;
    }

    /**
     * 按链路 recordId 回放该链路的全部事件(按 eventTime 正序)。
     *
     * @param recordId 链路标识
     * @return 每步的 {stepIndex, eventType, agentRole, description, payload, eventTime}
     */
    public List<Map<String, Object>> replayByRecordId(Integer recordId) {
        log.info("LearningChainService.replayByRecordId 事件流: 进入, recordId=" + recordId);
        List<Map<String, Object>> result; // 事件流日志临时变量
        if (recordId == null) {
            throw new BusinessException("链路标识(recordId)不能为空");
        }
        List<Eventlog> events = eventlogMapper.findByRecordId(recordId);
        if (events == null || events.isEmpty()) {
            result = new ArrayList<>();
            log.info("LearningChainService.replayByRecordId 事件流: 返回, 结果: 该链路暂无事件");
            return result;
        }
        // 按 eventTime 正序(理论上 mapper 已排序, 这里再兜底一次)
        events.sort(Comparator.comparing(Eventlog::getEventTime, Comparator.nullsLast(Comparator.naturalOrder())));
        result = new ArrayList<>();
        int stepIndex = 1;
        for (Eventlog e : events) {
            Map<String, Object> step = new LinkedHashMap<>();
            step.put("stepIndex", stepIndex++);
            step.put("eventType", e.getEventType());
            step.put("agentRole", e.getAgentRole());
            step.put("description", e.getEventDescription());
            step.put("payload", e.getPayload());
            step.put("eventTime", e.getEventTime() != null ? e.getEventTime().format(TIME_FMT) : null);
            result.add(step);
        }
        log.info("LearningChainService.replayByRecordId 事件流: 返回, 结果: 共 " + result.size() + " 步");
        return result;
    }

    /**
     * 链路一致性校验：检查该 recordId 的事件序列是否符合 PLAN→EXECUTE→EVALUATE 的基本走向。
     * 规则:
     * - 必须以 PLAN 开头, 必须以 EVALUATE 结尾;
     * - 中间允许 REVEAL/TUTOR 插入;
     * - 中间步骤的 agentRole code 必须非递减, 或允许回退重试(同 code 重复出现视为重试, 不算违规);
     * - 必须包含至少一次 EXECUTE 与一次 EVALUATE。
     *
     * @param recordId 链路标识
     * @return {consistent, totalSteps, planCount, executeCount, evaluateCount, violations}
     */
    public Map<String, Object> verifyChainConsistency(Integer recordId) {
        log.info("LearningChainService.verifyChainConsistency 事件流: 进入, recordId=" + recordId);
        Map<String, Object> result; // 事件流日志临时变量
        if (recordId == null) {
            throw new BusinessException("链路标识(recordId)不能为空");
        }
        List<Eventlog> events = eventlogMapper.findByRecordId(recordId);
        List<String> violations = new ArrayList<>();

        int totalSteps = events == null ? 0 : events.size();
        int planCount = 0;
        int executeCount = 0;
        int evaluateCount = 0;

        if (totalSteps == 0) {
            violations.add("链路为空: 未找到任何事件");
        } else {
            events.sort(Comparator.comparing(Eventlog::getEventTime, Comparator.nullsLast(Comparator.naturalOrder())));

            // 统计各类型数量
            for (Eventlog e : events) {
                String type = e.getEventType();
                if (EventType.PLAN.name().equals(type)) {
                    planCount++;
                } else if (EventType.EXECUTE.name().equals(type)) {
                    executeCount++;
                } else if (EventType.EVALUATE.name().equals(type)) {
                    evaluateCount++;
                }
            }

            // 规则1: 必须以 PLAN 开头
            String firstType = events.get(0).getEventType();
            if (!EventType.PLAN.name().equals(firstType)) {
                violations.add("链路必须以 PLAN 开头, 实际首步为 " + firstType);
            }
            // 规则2: 必须以 EVALUATE 结尾
            String lastType = events.get(events.size() - 1).getEventType();
            if (!EventType.EVALUATE.name().equals(lastType)) {
                violations.add("链路必须以 EVALUATE 结尾, 实际末步为 " + lastType);
            }
            // 规则3: 必须包含至少一次 EXECUTE 与一次 EVALUATE
            if (executeCount == 0) {
                violations.add("链路缺少 EXECUTE 步骤");
            }
            if (evaluateCount == 0) {
                violations.add("链路缺少 EVALUATE 步骤");
            }
            // 规则4: 中间步骤 agentRole code 非递减或允许回退重试(同 code 重复=重试)
            // 主链路顺序: PLAN(1) → EXECUTE(2) → REVEAL(3) → TUTOR(4) → EVALUATE(5)
            Integer prevCode = null;
            for (int i = 1; i < events.size(); i++) {
                Integer curCode = events.get(i).getAgentRole();
                if (curCode == null) {
                    continue;
                }
                if (prevCode != null && curCode < prevCode) {
                    // 回退: 仅允许回退到上一环节的同 code 重试场景(即 prevCode-1 >= curCode 且属于主链路环节)
                    // 这里采用宽松策略: 允许回退重试, 但回退幅度不能超过 1 个环节
                    if (prevCode - curCode > 1) {
                        violations.add("第 " + (i + 1) + " 步 agentRole 回退幅度过大: 从 " + prevCode + " 回退到 " + curCode);
                    }
                    // 回退幅度 <=1 视为重试, 不记违规
                }
                prevCode = curCode;
            }
        }

        Map<String, Object> verify = new LinkedHashMap<>();
        verify.put("consistent", violations.isEmpty());
        verify.put("totalSteps", totalSteps);
        verify.put("planCount", planCount);
        verify.put("executeCount", executeCount);
        verify.put("evaluateCount", evaluateCount);
        verify.put("violations", violations);
        result = verify;
        log.info("LearningChainService.verifyChainConsistency 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 教师端流程记录：聚合所有链路的概要列表。
     * 查出全部链路事件后按 recordId 分组聚合(数据量小, 内存分组可接受)。
     *
     * @return 每项 {recordId, totalSteps, consistent, firstEventTime, lastEventTime, taskDescription}
     */
    public List<Map<String, Object>> listChainRecords() {
        log.info("LearningChainService.listChainRecords 事件流: 进入");
        List<Map<String, Object>> result; // 事件流日志临时变量
        List<Eventlog> allChainEvents = eventlogMapper.findAllChainEvents();
        if (allChainEvents == null || allChainEvents.isEmpty()) {
            result = new ArrayList<>();
            log.info("LearningChainService.listChainRecords 事件流: 返回, 结果: 暂无链路记录");
            return result;
        }

        // 按 recordId 分组(保持插入顺序)
        Map<Integer, List<Eventlog>> grouped = allChainEvents.stream()
                .filter(e -> e.getEventDescription() != null)
                .collect(Collectors.groupingBy(
                        e -> extractRecordId(e.getEventDescription()),
                        LinkedHashMap::new,
                        Collectors.toList()));

        result = new ArrayList<>();
        for (Map.Entry<Integer, List<Eventlog>> entry : grouped.entrySet()) {
            Integer recordId = entry.getKey();
            List<Eventlog> events = entry.getValue();
            if (recordId == null || events.isEmpty()) {
                continue;
            }
            events.sort(Comparator.comparing(Eventlog::getEventTime, Comparator.nullsLast(Comparator.naturalOrder())));

            // 复用一致性校验逻辑判定该链路是否一致
            Map<String, Object> verify = verifyChainConsistency(recordId);
            boolean consistent = Boolean.TRUE.equals(verify.get("consistent"));

            // 提取任务描述(从 PLAN 事件 payload 中取)
            String taskDescription = extractTaskDescription(events);

            LocalDateTime firstTime = events.get(0).getEventTime();
            LocalDateTime lastTime = events.get(events.size() - 1).getEventTime();

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("recordId", recordId);
            item.put("totalSteps", events.size());
            item.put("consistent", consistent);
            item.put("firstEventTime", firstTime != null ? firstTime.format(TIME_FMT) : null);
            item.put("lastEventTime", lastTime != null ? lastTime.format(TIME_FMT) : null);
            item.put("taskDescription", taskDescription);
            result.add(item);
        }
        log.info("LearningChainService.listChainRecords 事件流: 返回, 结果: 共 " + result.size() + " 条链路");
        return result;
    }

    /**
     * 从 event_description 提取 recordId, 提取不到返回 null
     */
    private Integer extractRecordId(String description) {
        if (description == null) {
            return null;
        }
        Matcher m = RECORD_ID_PATTERN.matcher(description);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException e) {
                log.error("LearningChainService.extractRecordId 执行出错: " + e.getMessage(), e);
                return null;
            }
        }
        return null;
    }

    /**
     * 从链路事件列表中提取任务描述(优先取 PLAN 事件 payload 的 taskDescription 字段)
     */
    private String extractTaskDescription(List<Eventlog> events) {
        for (Eventlog e : events) {
            if (EventType.PLAN.name().equals(e.getEventType()) && e.getPayload() != null) {
                try {
                    Map<?, ?> map = objectMapper.readValue(e.getPayload(), Map.class);
                    Object td = map.get("taskDescription");
                    if (td != null) {
                        return td.toString();
                    }
                } catch (Exception ex) {
                    log.error("LearningChainService.extractTaskDescription 执行出错: " + ex.getMessage(), ex);
                }
            }
        }
        return null;
    }

    /**
     * 在 payload(JSON 字符串)中注入 recordId 字段。
     * 若 payload 本身是合法 JSON 对象则合并字段; 否则包装成 {recordId, originalPayload}。
     */
    private String injectRecordId(String payload, Integer recordId) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("recordId", recordId);
        if (payload != null && !payload.isBlank()) {
            try {
                Map<?, ?> parsed = objectMapper.readValue(payload, Map.class);
                map.putAll((Map<String, Object>) parsed);
                // recordId 优先(放在最前)
                Map<String, Object> ordered = new LinkedHashMap<>();
                ordered.put("recordId", recordId);
                for (Map.Entry<?, ?> en : parsed.entrySet()) {
                    if (!"recordId".equals(en.getKey())) {
                        ordered.put(String.valueOf(en.getKey()), en.getValue());
                    }
                }
                return toJson(ordered);
            } catch (Exception e) {
                // payload 非合法 JSON 对象, 原样保留
                log.error("LearningChainService.injectRecordId 执行出错: payload 非 JSON, 原样保留: " + e.getMessage());
                map.put("originalPayload", payload);
            }
        }
        return toJson(map);
    }

    /**
     * Map 转 JSON 字符串
     */
    private String toJson(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("LearningChainService.toJson 执行出错: " + e.getMessage(), e);
            return "{}";
        }
    }
}
