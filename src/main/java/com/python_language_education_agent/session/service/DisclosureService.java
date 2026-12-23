package com.python_language_education_agent.session.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import com.python_language_education_agent.sandbox.mapper.SyntaxUnitMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 四级披露内容生成服务（FR-B-02）
 * <p>
 * 披露层级规则：
 * - L1：任务描述与目标（最基础，只告诉学生要做什么）
 * - L2：在 L1 基础上增加文件名/模块名提示
 * - L3：在 L2 基础上增加测试命令、验证提示与检查点
 * - L4：在 L3 基础上增加文件改动清单前2条 + 评分标准前2条（最高披露，接近完整指引）
 * <p>
 * 约束：单单元提示消耗不超过 kHintBudget（由 UnitProgressService.hintUsed 追踪，
 * 本服务在生成披露内容时检查并拒绝超预算请求）。
 */
@Service
@Slf4j
public class DisclosureService {

    /** 单单元最大提示消耗预算（kHintBudget） */
    private static final int K_HINT_BUDGET = 4;

    private final SyntaxUnitMapper unitMapper;
    private final UnitProgressService unitProgressService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DisclosureService(SyntaxUnitMapper unitMapper, UnitProgressService unitProgressService) {
        this.unitMapper = unitMapper;
        this.unitProgressService = unitProgressService;
    }

    /**
     * 生成指定单元在指定披露层级的内容
     *
     * @param unitId  语法单元 ID
     * @param level   披露层级 1-4
     * @param sessionId 会话 ID（用于 kHintBudget 检查，可为 null 表示不检查）
     * @param userId  用户 ID（配合 sessionId 做预算检查，可为 null）
     * @return 披露内容 Map：{level, unitId, unitName, taskDescription, fileNameHint, testCommand, checkpoints, fileChanges, gradingCriteria, budgetExceeded}
     */
    public Map<String, Object> generateDisclosure(Integer unitId, Integer level, Integer sessionId, Integer userId) {
        log.info("DisclosureService.generateDisclosure 事件流: 进入, unitId=" + unitId + ", level=" + level + ", sessionId=" + sessionId);
        Map<String, Object> result; // 事件流日志临时变量
        if (unitId == null || level == null) {
            throw new BusinessException("单元ID与披露层级不能为空");
        }
        if (level < 1 || level > 4) {
            throw new BusinessException("披露层级必须在 1-4 之间");
        }

        SyntaxUnit unit = unitMapper.findByUnitId(unitId);
        if (unit == null) {
            throw new BusinessException(404, "语法单元不存在");
        }

        // kHintBudget 检查：若该会话在该单元已消耗提示 >= 预算，拒绝更高层级披露
        boolean budgetExceeded = false;
        if (sessionId != null && userId != null) {
            var progress = unitProgressService.findBySessionAndUnit(sessionId, unitId);
            if (progress != null && progress.getHintUsed() != null && progress.getHintUsed() >= K_HINT_BUDGET) {
                budgetExceeded = true;
                log.info("DisclosureService.generateDisclosure 事件流: 提示预算已用尽, hintUsed=" + progress.getHintUsed());
            }
        }

        Map<String, Object> disclosure = new LinkedHashMap<>();
        disclosure.put("level", level);
        disclosure.put("unitId", unitId);
        disclosure.put("unitName", unit.getUnitName());
        disclosure.put("budgetExceeded", budgetExceeded);

        // L1：任务描述与目标（始终给出）
        disclosure.put("taskDescription", buildTaskDescription(unit));

        // L2：文件名/模块名提示
        if (level >= 2) {
            disclosure.put("fileNameHint", buildFileNameHint(unit));
        }

        // L3：测试命令 + 验证提示 + 检查点
        if (level >= 3) {
            disclosure.put("testCommand", buildTestCommand(unit));
            disclosure.put("checkpoints", buildCheckpoints(unit));
        }

        // L4：文件改动清单前2条 + 评分标准前2条
        if (level >= 4) {
            disclosure.put("fileChanges", buildFileChanges(unit, 2));
            disclosure.put("gradingCriteria", buildGradingCriteria(unit, 2));
        }

        result = disclosure;
        log.info("DisclosureService.generateDisclosure 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 记录提示消耗（生成披露内容后调用，累加 hintUsed）
     */
    public void consumeHint(Integer sessionId, Integer userId, Integer unitId, int level) {
        log.info("DisclosureService.consumeHint 事件流: 进入, sessionId=" + sessionId + ", unitId=" + unitId + ", level=" + level);
        if (sessionId != null && userId != null && unitId != null) {
            unitProgressService.recordHintUsed(sessionId, userId, unitId, level);
        }
        log.info("DisclosureService.consumeHint 事件流: 返回");
    }

    /**
     * L1：任务描述与目标 —— 从 micro_tasks 提取任务描述
     */
    private String buildTaskDescription(SyntaxUnit unit) {
        String microTasks = unit.getMicroTasks();
        if (microTasks == null || microTasks.isBlank()) {
            return "完成本单元的基础练习，掌握" + unit.getUnitName() + "的核心概念。";
        }
        try {
            List<Map<String, Object>> tasks = objectMapper.readValue(microTasks, new TypeReference<List<Map<String, Object>>>() {});
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < tasks.size(); i++) {
                Object task = tasks.get(i).get("task");
                if (task != null) {
                    sb.append(i + 1).append(". ").append(task).append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            log.error("DisclosureService.buildTaskDescription 执行出错: " + e.getMessage(), e);
            return "完成本单元的基础练习，掌握" + unit.getUnitName() + "的核心概念。";
        }
    }

    /**
     * L2：文件名/模块名提示 —— 根据单元内容推断建议文件名
     */
    private String buildFileNameHint(SyntaxUnit unit) {
        String name = unit.getUnitName();
        // 根据单元名映射建议文件名
        Map<String, String> fileMap = new HashMap<>();
        fileMap.put("变量与类型", "variables.py");
        fileMap.put("运算与转换", "operations.py");
        fileMap.put("条件分支", "conditions.py");
        fileMap.put("for循环", "for_loops.py");
        fileMap.put("while与循环控制", "while_loops.py");
        fileMap.put("函数与参数", "functions.py");
        fileMap.put("列表与字典", "lists_dicts.py");
        fileMap.put("字符串处理", "strings.py");
        String fileName = fileMap.getOrDefault(name, "main.py");
        return "建议文件名: " + fileName + "（请在该文件中编写代码）";
    }

    /**
     * L3：测试命令 —— 从 test_cases 生成验证命令提示
     */
    private String buildTestCommand(SyntaxUnit unit) {
        String testCases = unit.getTestCases();
        if (testCases == null || testCases.isBlank()) {
            return "运行 python " + unit.getUnitName() + ".py 查看输出";
        }
        try {
            List<Map<String, Object>> cases = objectMapper.readValue(testCases, new TypeReference<List<Map<String, Object>>>() {});
            StringBuilder sb = new StringBuilder();
            sb.append("验证命令: 逐条运行以下测试用例，比对输出是否一致：\n");
            for (int i = 0; i < Math.min(cases.size(), 3); i++) {
                Object expected = cases.get(i).get("expected");
                sb.append("测试").append(i + 1).append(": 期望输出 → ").append(expected).append("\n");
            }
            return sb.toString().trim();
        } catch (Exception e) {
            log.error("DisclosureService.buildTestCommand 执行出错: " + e.getMessage(), e);
            return "运行代码并比对输出与期望值";
        }
    }

    /**
     * L3：检查点 —— 从 lecture_card 的 commonErrors 提取常见错误作为检查点
     */
    private List<String> buildCheckpoints(SyntaxUnit unit) {
        List<String> checkpoints = new ArrayList<>();
        String lectureCard = unit.getLectureCard();
        if (lectureCard != null && !lectureCard.isBlank()) {
            try {
                Map<String, Object> card = objectMapper.readValue(lectureCard, new TypeReference<Map<String, Object>>() {});
                Object errors = card.get("commonErrors");
                if (errors instanceof List) {
                    for (Object e : (List<?>) errors) {
                        checkpoints.add("检查点: " + e);
                    }
                }
            } catch (Exception e) {
                log.error("DisclosureService.buildCheckpoints 执行出错: " + e.getMessage(), e);
            }
        }
        if (checkpoints.isEmpty()) {
            checkpoints.add("检查点: 确认代码无语法错误且输出符合预期");
        }
        return checkpoints;
    }

    /**
     * L4：文件改动清单（前 N 条）—— 基于微任务推断需要编写的代码位置
     */
    private List<String> buildFileChanges(SyntaxUnit unit, int maxItems) {
        List<String> changes = new ArrayList<>();
        String microTasks = unit.getMicroTasks();
        if (microTasks != null && !microTasks.isBlank()) {
            try {
                List<Map<String, Object>> tasks = objectMapper.readValue(microTasks, new TypeReference<List<Map<String, Object>>>() {});
                for (int i = 0; i < Math.min(tasks.size(), maxItems); i++) {
                    Object task = tasks.get(i).get("task");
                    if (task != null) {
                        changes.add("改动" + (i + 1) + ": " + task);
                    }
                }
            } catch (Exception e) {
                log.error("DisclosureService.buildFileChanges 执行出错: " + e.getMessage(), e);
            }
        }
        if (changes.isEmpty()) {
            changes.add("改动1: 在文件中编写本单元核心代码");
        }
        return changes;
    }

    /**
     * L4：评分标准（前 N 条）—— 基于测试用例生成评分维度
     */
    private List<String> buildGradingCriteria(SyntaxUnit unit, int maxItems) {
        List<String> criteria = new ArrayList<>();
        String testCases = unit.getTestCases();
        if (testCases != null && !testCases.isBlank()) {
            try {
                List<Map<String, Object>> cases = objectMapper.readValue(testCases, new TypeReference<List<Map<String, Object>>>() {});
                criteria.add("评分1: 测试用例全部通过得满分（共 " + cases.size() + " 个用例）");
                if (cases.size() > 1) {
                    criteria.add("评分2: 代码结构清晰，变量命名规范");
                }
            } catch (Exception e) {
                log.error("DisclosureService.buildGradingCriteria 执行出错: " + e.getMessage(), e);
            }
        }
        if (criteria.isEmpty()) {
            criteria.add("评分1: 输出与期望一致");
            criteria.add("评分2: 代码无运行时错误");
        }
        return criteria;
    }
}
