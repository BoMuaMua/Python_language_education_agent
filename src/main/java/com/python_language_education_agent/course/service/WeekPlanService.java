package com.python_language_education_agent.course.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.course.entity.CourseWeekPlan;
import com.python_language_education_agent.course.entity.WeekSubtask;
import com.python_language_education_agent.course.entity.WeekSubmission;
import com.python_language_education_agent.course.mapper.CourseWeekPlanMapper;
import com.python_language_education_agent.course.mapper.WeekSubtaskMapper;
import com.python_language_education_agent.course.mapper.WeekSubmissionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 八周课程编排服务（E-01 周计划 + 子任务提交入口校验）
 * getWeekPlans / getWeekDetail / submitSubtask / generateTemplate
 */
@Service
@Slf4j
public class WeekPlanService {

    /** 周号有效范围（1-8） */
    private static final int WEEK_MIN = 1;
    private static final int WEEK_MAX = 8;
    /** writeup 子任务内容最小字数 */
    private static final int WRITEUP_MIN_CHARS = 100;
    /** verify_test 子任务通过关键词 */
    private static final String[] PASS_KEYWORDS = {"PASS", "通过"};
    /** 六类子任务类型（顺序即提交链建议顺序） */
    private static final String[] SUBTASK_TYPES = {"task_desc", "code_impl", "verify_test", "writeup", "reflection", "submit_check"};

    private final CourseWeekPlanMapper weekPlanMapper;
    private final WeekSubtaskMapper subtaskMapper;
    private final WeekSubmissionMapper submissionMapper;

    public WeekPlanService(CourseWeekPlanMapper weekPlanMapper, WeekSubtaskMapper subtaskMapper, WeekSubmissionMapper submissionMapper) {
        this.weekPlanMapper = weekPlanMapper;
        this.subtaskMapper = subtaskMapper;
        this.submissionMapper = submissionMapper;
    }

    /**
     * 获取8周概要列表
     *
     * @return [{weekNo, weekTitle, description, subtaskCount}]
     */
    public List<Map<String, Object>> getWeekPlans() {
        log.info("WeekPlanService.getWeekPlans 事件流: 进入");
        List<Map<String, Object>> result; // 事件流日志临时变量
        List<CourseWeekPlan> plans = weekPlanMapper.findAll();
        List<Map<String, Object>> list = new ArrayList<>();
        for (CourseWeekPlan plan : plans) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("weekNo", plan.getWeekNo());
            item.put("weekTitle", plan.getWeekTitle());
            item.put("description", plan.getDescription());
            item.put("subtaskCount", subtaskMapper.findByPlanId(plan.getPlanId()).size());
            list.add(item);
        }
        result = list;
        log.info("WeekPlanService.getWeekPlans 事件流: 返回, 结果条数: " + result.size());
        return result;
    }

    /**
     * 获取某周详情（含子任务与当前用户提交状态）
     *
     * @param weekNo 周号 (1-8)
     * @return {weekNo, weekTitle, description, subtasks:[{subtaskId, subtaskType, title, content, sortOrder, required, submitted, verified}]}
     */
    public Map<String, Object> getWeekDetail(Integer weekNo) {
        log.info("WeekPlanService.getWeekDetail 事件流: 进入, weekNo=" + weekNo);
        Map<String, Object> result; // 事件流日志临时变量
        checkWeekNo(weekNo);
        CourseWeekPlan plan = weekPlanMapper.findByWeekNo(weekNo);
        if (plan == null) {
            log.error("WeekPlanService.getWeekDetail 事件流: 出错, 周计划不存在, weekNo=" + weekNo);
            throw new BusinessException(400, "周计划不存在: weekNo=" + weekNo);
        }
        // 事件流日志临时变量: 当前登录用户提交记录映射 (subtaskId -> 提交记录)
        Map<Integer, WeekSubmission> submissionMap = getSubmissionMap(weekNo);

        List<WeekSubtask> subtasks = subtaskMapper.findByPlanId(plan.getPlanId());
        List<Map<String, Object>> subtaskList = new ArrayList<>();
        for (WeekSubtask st : subtasks) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("subtaskId", st.getSubtaskId());
            item.put("subtaskType", st.getSubtaskType());
            item.put("title", st.getTitle());
            item.put("content", st.getContent());
            item.put("sortOrder", st.getSortOrder());
            item.put("required", st.getRequired());
            WeekSubmission sub = submissionMap.get(st.getSubtaskId());
            item.put("submitted", sub != null);
            item.put("verified", sub != null && sub.getVerified() != null && sub.getVerified() == 1);
            subtaskList.add(item);
        }

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("weekNo", plan.getWeekNo());
        detail.put("weekTitle", plan.getWeekTitle());
        detail.put("description", plan.getDescription());
        detail.put("subtasks", subtaskList);
        result = detail;
        log.info("WeekPlanService.getWeekDetail 事件流: 返回, weekNo=" + weekNo + ", 子任务数: " + subtaskList.size());
        return result;
    }

    /**
     * 提交子任务（入口校验 + 校验通过后入库/更新）
     *
     * @param userId    提交用户ID
     * @param weekNo    周号 (1-8)
     * @param subtaskId 子任务ID
     * @param content   提交内容
     * @return 校验结果 {submissionId, verified, verifyMsg}
     */
    public Result<Map<String, Object>> submitSubtask(Integer userId, Integer weekNo, Integer subtaskId, String content) {
        log.info("WeekPlanService.submitSubtask 事件流: 进入, userId=" + userId + ", weekNo=" + weekNo + ", subtaskId=" + subtaskId + ", content长度=" + (content == null ? 0 : content.length()));
        Result<Map<String, Object>> result; // 事件流日志临时变量
        try {
            // ===== 基础校验 =====
            if (userId == null) {
                log.warn("WeekPlanService.submitSubtask 事件流: userId为空, 拒绝");
                result = Result.error("用户未登录");
                log.info("WeekPlanService.submitSubtask 事件流: 返回, 结果: " + result);
                return result;
            }
            checkWeekNo(weekNo);
            if (subtaskId == null) {
                log.warn("WeekPlanService.submitSubtask 事件流: subtaskId为空, 拒绝");
                result = Result.error("subtaskId不能为空");
                log.info("WeekPlanService.submitSubtask 事件流: 返回, 结果: " + result);
                return result;
            }

            // ===== 校验子任务属于该周 =====
            WeekSubtask subtask = subtaskMapper.findBySubtaskId(subtaskId);
            CourseWeekPlan plan = weekPlanMapper.findByWeekNo(weekNo);
            if (plan == null) {
                log.warn("WeekPlanService.submitSubtask 事件流: 周计划不存在, weekNo=" + weekNo);
                result = Result.error("周计划不存在: weekNo=" + weekNo);
                log.info("WeekPlanService.submitSubtask 事件流: 返回, 结果: " + result);
                return result;
            }
            if (subtask == null || !plan.getPlanId().equals(subtask.getPlanId())) {
                log.warn("WeekPlanService.submitSubtask 事件流: 子任务不属于该周, weekNo=" + weekNo + ", subtaskId=" + subtaskId);
                result = Result.error("子任务不属于该周: subtaskId=" + subtaskId);
                log.info("WeekPlanService.submitSubtask 事件流: 返回, 结果: " + result);
                return result;
            }

            // ===== 按子任务类型分派校验 =====
            String type = subtask.getSubtaskType() == null ? "" : subtask.getSubtaskType();
            String rejectMsg = validateByType(type, weekNo, subtask, content);
            if (rejectMsg != null) {
                log.warn("WeekPlanService.submitSubtask 事件流: 校验拒绝, type=" + type + ", msg=" + rejectMsg);
                // 校验不通过也落库(verified=0)便于追踪
                Integer rejectedId = saveOrUpdateSubmission(userId, weekNo, subtaskId, content, 0, rejectMsg);
                Map<String, Object> data = new LinkedHashMap<>();
                data.put("submissionId", rejectedId);
                data.put("verified", 0);
                data.put("verifyMsg", rejectMsg);
                result = Result.success("校验未通过", data);
                log.info("WeekPlanService.submitSubtask 事件流: 返回, 结果: " + result);
                return result;
            }

            // ===== 校验通过 =====
            Integer submissionId = saveOrUpdateSubmission(userId, weekNo, subtaskId, content, 1, "校验通过");
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("submissionId", submissionId);
            data.put("verified", 1);
            data.put("verifyMsg", "校验通过");
            result = Result.success("提交成功", data);
            log.info("WeekPlanService.submitSubtask 事件流: 返回, 结果: " + result);
            return result;
        } catch (BusinessException e) {
            log.error("WeekPlanService.submitSubtask 事件流: 业务异常, weekNo=" + weekNo + ", subtaskId=" + subtaskId + ", msg=" + e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("WeekPlanService.submitSubtask 事件流: 系统异常, weekNo=" + weekNo + ", subtaskId=" + subtaskId, e);
            throw new BusinessException(500, "提交失败: " + e.getMessage());
        }
    }

    /**
     * 一键生成该周提交模板
     *
     * @param weekNo 周号 (1-8)
     * @return {weekNo, weekTitle, template: {task_desc: "...", code_impl: "...", ...}}
     */
    public Map<String, Object> generateTemplate(Integer weekNo) {
        log.info("WeekPlanService.generateTemplate 事件流: 进入, weekNo=" + weekNo);
        Map<String, Object> result; // 事件流日志临时变量
        checkWeekNo(weekNo);
        CourseWeekPlan plan = weekPlanMapper.findByWeekNo(weekNo);
        if (plan == null) {
            log.error("WeekPlanService.generateTemplate 事件流: 出错, 周计划不存在, weekNo=" + weekNo);
            throw new BusinessException(400, "周计划不存在: weekNo=" + weekNo);
        }
        List<WeekSubtask> subtasks = subtaskMapper.findByPlanId(plan.getPlanId());
        Map<String, Object> template = new LinkedHashMap<>();
        for (WeekSubtask st : subtasks) {
            template.put(st.getSubtaskType(), buildTemplateText(plan, st));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("weekNo", plan.getWeekNo());
        data.put("weekTitle", plan.getWeekTitle());
        data.put("template", template);
        result = data;
        log.info("WeekPlanService.generateTemplate 事件流: 返回, weekNo=" + weekNo + ", 模板数: " + template.size());
        return result;
    }

    // ==================== 私有方法 ====================

    /**
     * 创建周计划（管理端）
     */
    public Map<String, Object> createPlan(Integer weekNo, String weekTitle, String description, Integer orderIndex) {
        log.info("WeekPlanService.createPlan 事件流: 进入, weekNo=" + weekNo + ", weekTitle=" + weekTitle);
        Map<String, Object> result; // 事件流日志临时变量
        checkWeekNo(weekNo);
        if (weekPlanMapper.findByWeekNo(weekNo) != null) {
            throw new BusinessException(400, "该周号已存在周计划: weekNo=" + weekNo);
        }
        CourseWeekPlan plan = new CourseWeekPlan();
        plan.setWeekNo(weekNo);
        plan.setWeekTitle(weekTitle);
        plan.setDescription(description);
        plan.setOrderIndex(orderIndex != null ? orderIndex : weekNo);
        plan.setCreateTime(LocalDateTime.now());
        weekPlanMapper.insert(plan);
        result = getWeekDetail(weekNo);
        log.info("WeekPlanService.createPlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新周计划（管理端）
     */
    public Map<String, Object> updatePlan(Integer weekNo, String weekTitle, String description, Integer orderIndex) {
        log.info("WeekPlanService.updatePlan 事件流: 进入, weekNo=" + weekNo + ", weekTitle=" + weekTitle);
        Map<String, Object> result; // 事件流日志临时变量
        checkWeekNo(weekNo);
        CourseWeekPlan plan = weekPlanMapper.findByWeekNo(weekNo);
        if (plan == null) {
            throw new BusinessException(400, "周计划不存在: weekNo=" + weekNo);
        }
        if (weekTitle != null) {
            plan.setWeekTitle(weekTitle);
        }
        if (description != null) {
            plan.setDescription(description);
        }
        if (orderIndex != null) {
            plan.setOrderIndex(orderIndex);
        }
        weekPlanMapper.update(plan);
        result = getWeekDetail(weekNo);
        log.info("WeekPlanService.updatePlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除周计划及其子任务（管理端）
     */
    public void deletePlan(Integer weekNo) {
        log.info("WeekPlanService.deletePlan 事件流: 进入, weekNo=" + weekNo);
        checkWeekNo(weekNo);
        CourseWeekPlan plan = weekPlanMapper.findByWeekNo(weekNo);
        if (plan == null) {
            throw new BusinessException(400, "周计划不存在: weekNo=" + weekNo);
        }
        for (WeekSubtask st : subtaskMapper.findByPlanId(plan.getPlanId())) {
            subtaskMapper.delete(st.getSubtaskId());
        }
        weekPlanMapper.delete(plan.getPlanId());
        log.info("WeekPlanService.deletePlan 事件流: 返回, 结果: 已删除 weekNo=" + weekNo);
    }

    /**
     * 批量覆盖某周子任务（管理端：先删后按数组顺序重建）
     */
    public Map<String, Object> saveSubtasks(Integer weekNo, List<Map<String, Object>> subtasks) {
        log.info("WeekPlanService.saveSubtasks 事件流: 进入, weekNo=" + weekNo + ", 子任务数=" + (subtasks == null ? 0 : subtasks.size()));
        Map<String, Object> result; // 事件流日志临时变量
        checkWeekNo(weekNo);
        CourseWeekPlan plan = weekPlanMapper.findByWeekNo(weekNo);
        if (plan == null) {
            throw new BusinessException(400, "周计划不存在: weekNo=" + weekNo);
        }
        if (subtasks == null || subtasks.isEmpty()) {
            throw new BusinessException(400, "子任务列表不能为空");
        }
        for (WeekSubtask st : subtaskMapper.findByPlanId(plan.getPlanId())) {
            subtaskMapper.delete(st.getSubtaskId());
        }
        int order = 1;
        for (Map<String, Object> item : subtasks) {
            String type = item.get("subtaskType") == null ? null : String.valueOf(item.get("subtaskType"));
            if (type == null || type.isBlank()) {
                throw new BusinessException(400, "第 " + order + " 条子任务类型不能为空");
            }
            boolean known = false;
            for (String t : SUBTASK_TYPES) {
                if (t.equals(type)) {
                    known = true;
                    break;
                }
            }
            if (!known) {
                throw new BusinessException(400, "子任务类型非法: " + type);
            }
            WeekSubtask st = new WeekSubtask();
            st.setPlanId(plan.getPlanId());
            st.setSubtaskType(type);
            st.setTitle(item.get("title") == null ? null : String.valueOf(item.get("title")));
            st.setContent(item.get("content") == null ? null : String.valueOf(item.get("content")));
            st.setSortOrder(order);
            Object required = item.get("required");
            st.setRequired(required != null && "1".equals(String.valueOf(required)) ? 1 : 0);
            st.setCreateTime(LocalDateTime.now());
            subtaskMapper.insert(st);
            order++;
        }
        result = getWeekDetail(weekNo);
        log.info("WeekPlanService.saveSubtasks 事件流: 返回, 结果: 子任务数=" + (order - 1));
        return result;
    }

    /**
     * 删除单个子任务（管理端）
     */
    public void deleteSubtask(Integer subtaskId) {
        log.info("WeekPlanService.deleteSubtask 事件流: 进入, subtaskId=" + subtaskId);
        if (subtaskId == null) {
            throw new BusinessException(400, "子任务 ID 不能为空");
        }
        WeekSubtask st = subtaskMapper.findBySubtaskId(subtaskId);
        if (st == null) {
            throw new BusinessException(404, "子任务不存在");
        }
        subtaskMapper.delete(subtaskId);
        log.info("WeekPlanService.deleteSubtask 事件流: 返回, 结果: 已删除 subtaskId=" + subtaskId);
    }

    /**
     * 校验周号在 1-8 范围内，非法抛 BusinessException
     */
    private void checkWeekNo(Integer weekNo) {
        log.info("WeekPlanService.checkWeekNo 事件流: 进入, weekNo=" + weekNo);
        if (weekNo == null || weekNo < WEEK_MIN || weekNo > WEEK_MAX) {
            log.warn("WeekPlanService.checkWeekNo 事件流: 周号非法, weekNo=" + weekNo);
            throw new BusinessException(400, "周号无效, 必须在 " + WEEK_MIN + "-" + WEEK_MAX + " 之间: weekNo=" + weekNo);
        }
        log.info("WeekPlanService.checkWeekNo 事件流: 返回, 校验通过");
    }

    /**
     * 按子任务类型分派入口校验
     *
     * @return 拒绝消息, null 表示校验通过
     */
    private String validateByType(String type, Integer weekNo, WeekSubtask subtask, String content) {
        log.info("WeekPlanService.validateByType 事件流: 进入, type=" + type + ", weekNo=" + weekNo + ", subtaskId=" + subtask.getSubtaskId());
        String result; // 事件流日志临时变量
        switch (type) {
            case "writeup" -> {
                // writeup: 内容不能为空且不少于100字
                if (content == null || content.trim().length() < WRITEUP_MIN_CHARS) {
                    result = "writeup内容不足100字";
                } else {
                    result = null;
                }
            }
            case "verify_test" -> {
                // verify_test: 内容必须包含 PASS 或 通过 关键词
                if (content == null || !containsAnyKeyword(content)) {
                    result = "测试未通过";
                } else {
                    result = null;
                }
            }
            case "submit_check" -> {
                // submit_check: 检查该周其他5个子任务是否都已提交且 verified=1
                List<WeekSubtask> subtasks = subtaskMapper.findByPlanId(subtask.getPlanId());
                Map<Integer, WeekSubmission> submissionMap = getSubmissionMap(weekNo);
                List<String> missing = new ArrayList<>();
                for (WeekSubtask other : subtasks) {
                    if (other.getSubtaskId().equals(subtask.getSubtaskId())) {
                        continue; // 跳过自己
                    }
                    WeekSubmission sub = submissionMap.get(other.getSubtaskId());
                    boolean ok = sub != null && sub.getVerified() != null && sub.getVerified() == 1;
                    if (!ok) {
                        missing.add(other.getTitle() != null ? other.getTitle() : other.getSubtaskType());
                    }
                }
                result = missing.isEmpty() ? null : "缺少前置子任务: " + String.join("、", missing);
            }
            default -> {
                // task_desc / code_impl / reflection: 基础校验, 内容非空即可
                if (content == null || content.trim().isEmpty()) {
                    result = "提交内容不能为空";
                } else {
                    result = null;
                }
            }
        }
        log.info("WeekPlanService.validateByType 事件流: 返回, type=" + type + ", 结果: " + (result == null ? "校验通过" : "拒绝: " + result));
        return result;
    }

    /**
     * 内容是否包含任一通过关键词 (PASS / 通过)
     */
    private boolean containsAnyKeyword(String content) {
        log.info("WeekPlanService.containsAnyKeyword 事件流: 进入");
        boolean result; // 事件流日志临时变量
        if (content == null) {
            result = false;
        } else {
            result = false;
            for (String kw : PASS_KEYWORDS) {
                if (content.contains(kw)) {
                    result = true;
                    break;
                }
            }
        }
        log.info("WeekPlanService.containsAnyKeyword 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前登录用户该周的提交记录映射 (subtaskId -> 提交记录)
     * 未登录时返回空映射（仅看提交状态, 不做归属校验）
     */
    private Map<Integer, WeekSubmission> getSubmissionMap(Integer weekNo) {
        log.info("WeekPlanService.getSubmissionMap 事件流: 进入, weekNo=" + weekNo);
        Map<Integer, WeekSubmission> result; // 事件流日志临时变量
        Map<Integer, WeekSubmission> map = new HashMap<>();
        com.python_language_education_agent.auth.context.UserContext.CurrentUser user =
                com.python_language_education_agent.auth.context.UserContext.getCurrentUser();
        if (user != null) {
            List<WeekSubmission> subs = submissionMapper.findByUserAndWeek(user.getUserId(), weekNo);
            for (WeekSubmission sub : subs) {
                map.put(sub.getSubtaskId(), sub);
            }
        }
        result = map;
        log.info("WeekPlanService.getSubmissionMap 事件流: 返回, 记录数: " + result.size());
        return result;
    }

    /**
     * 保存或更新提交记录（同一用户同一周同一子任务重复提交时更新已有记录）
     *
     * @return 提交记录ID
     */
    private Integer saveOrUpdateSubmission(Integer userId, Integer weekNo, Integer subtaskId, String content, Integer verified, String verifyMsg) {
        log.info("WeekPlanService.saveOrUpdateSubmission 事件流: 进入, userId=" + userId + ", weekNo=" + weekNo + ", subtaskId=" + subtaskId + ", verified=" + verified);
        Integer result; // 事件流日志临时变量
        WeekSubmission existing = submissionMapper.findByUserWeekSubtask(userId, weekNo, subtaskId);
        if (existing != null) {
            // 重复提交: 更新已有记录
            existing.setContent(content);
            existing.setVerified(verified);
            existing.setVerifyMsg(verifyMsg);
            existing.setSubmittedAt(LocalDateTime.now());
            submissionMapper.update(existing);
            result = existing.getSubmissionId();
            log.info("WeekPlanService.saveOrUpdateSubmission 事件流: 返回, 更新记录, submissionId=" + result);
            return result;
        }
        WeekSubmission submission = new WeekSubmission();
        submission.setUserId(userId);
        submission.setWeekNo(weekNo);
        submission.setSubtaskId(subtaskId);
        submission.setContent(content);
        submission.setVerified(verified);
        submission.setVerifyMsg(verifyMsg);
        submission.setSubmittedAt(LocalDateTime.now());
        result = submissionMapper.insert(submission);
        log.info("WeekPlanService.saveOrUpdateSubmission 事件流: 返回, 新插入记录, submissionId=" + result);
        return result;
    }

    /**
     * 生成单个子任务的提交模板文本（标题 + 内容提示 + 占位符）
     */
    private String buildTemplateText(CourseWeekPlan plan, WeekSubtask st) {
        log.info("WeekPlanService.buildTemplateText 事件流: 进入, subtaskId=" + st.getSubtaskId() + ", type=" + st.getSubtaskType());
        String result; // 事件流日志临时变量
        StringBuilder sb = new StringBuilder();
        sb.append("【第").append(plan.getWeekNo()).append("周】").append(plan.getWeekTitle()).append("\n");
        sb.append("子任务: ").append(st.getTitle()).append("\n");
        if (st.getContent() != null && !st.getContent().isEmpty()) {
            sb.append("要求: ").append(st.getContent()).append("\n");
        }
        sb.append("提示: ").append(templateHint(st.getSubtaskType())).append("\n");
        sb.append("---- 在此填写你的提交内容 ----\n");
        result = sb.toString();
        log.info("WeekPlanService.buildTemplateText 事件流: 返回");
        return result;
    }

    /**
     * 按子任务类型返回填写提示
     */
    private String templateHint(String type) {
        log.info("WeekPlanService.templateHint 事件流: 进入, type=" + type);
        String result; // 事件流日志临时变量
        result = switch (type == null ? "" : type) {
            case "task_desc" -> "请用自己的话复述本周任务目标与完成标准";
            case "code_impl" -> "请粘贴本周实现的代码, 并附简要实现思路说明";
            case "verify_test" -> "请粘贴测试运行结果, 结果中需包含 PASS 或 通过 字样";
            case "writeup" -> "请撰写不少于一百字的学习总结, 包括收获、困难与改进方向";
            case "reflection" -> "请反思本周学习方法的有效性, 并提出下周的调整计划";
            case "submit_check" -> "请逐项自查本周六个子任务是否全部完成并通过校验";
            default -> "请按子任务要求填写提交内容";
        };
        log.info("WeekPlanService.templateHint 事件流: 返回, 结果: " + result);
        return result;
    }
}
