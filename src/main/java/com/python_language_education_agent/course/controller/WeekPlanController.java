package com.python_language_education_agent.course.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.course.entity.vo.WeekPlanSaveVo;
import com.python_language_education_agent.course.entity.vo.WeekSubtaskBatchVo;
import com.python_language_education_agent.course.entity.vo.WeekSubtaskSaveVo;
import com.python_language_education_agent.course.entity.vo.WeekSubmitVo;
import com.python_language_education_agent.course.service.WeekPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 八周课程周计划接口（E-01 周编排 + 子任务提交入口校验，登录即可）
 */
@RestController
@RequestMapping("/api/weeks")
@Slf4j
public class WeekPlanController {

    private final WeekPlanService weekPlanService;

    public WeekPlanController(WeekPlanService weekPlanService) {
        this.weekPlanService = weekPlanService;
    }

    /**
     * GET /api/weeks — 获取8周概要列表（登录即可）
     */
    @GetMapping
    public Result<List<Map<String, Object>>> listWeeks() {
        log.info("WeekPlanController.listWeeks 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success(weekPlanService.getWeekPlans());
        log.info("WeekPlanController.listWeeks 事件流: 返回, 结果条数: " + (result.getData() == null ? 0 : result.getData().size()));
        return result;
    }

    /**
     * GET /api/weeks/{weekNo} — 获取某周详情（含子任务提交状态）
     */
    @GetMapping("/{weekNo}")
    public Result<Map<String, Object>> getWeekDetail(@PathVariable Integer weekNo) {
        log.info("WeekPlanController.getWeekDetail 事件流: 进入, weekNo=" + weekNo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success(weekPlanService.getWeekDetail(weekNo));
        log.info("WeekPlanController.getWeekDetail 事件流: 返回, weekNo=" + weekNo);
        return result;
    }

    /**
     * POST /api/weeks/{weekNo}/submit — 提交子任务（入口校验）
     */
    @PostMapping("/{weekNo}/submit")
    public Result<Map<String, Object>> submitSubtask(@PathVariable Integer weekNo, @RequestBody WeekSubmitVo vo) {
        log.info("WeekPlanController.submitSubtask 事件流: 进入, weekNo=" + weekNo + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        result = weekPlanService.submitSubtask(userId, weekNo, vo.getSubtaskId(), vo.getContent());
        log.info("WeekPlanController.submitSubtask 事件流: 返回, weekNo=" + weekNo + ", code=" + result.getCode());
        return result;
    }

    /**
     * POST /api/weeks/{weekNo}/template — 一键生成该周提交模板
     */
    @PostMapping("/{weekNo}/template")
    public Result<Map<String, Object>> generateTemplate(@PathVariable Integer weekNo) {
        log.info("WeekPlanController.generateTemplate 事件流: 进入, weekNo=" + weekNo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success(weekPlanService.generateTemplate(weekNo));
        log.info("WeekPlanController.generateTemplate 事件流: 返回, weekNo=" + weekNo);
        return result;
    }

    /**
     * POST /api/weeks — 创建周计划（管理端，教师或超管）
     */
    @PostMapping
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createPlan(@RequestBody WeekPlanSaveVo vo) {
        log.info("WeekPlanController.createPlan 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success("周计划创建成功", weekPlanService.createPlan(vo.getWeekNo(), vo.getWeekTitle(), vo.getDescription(), vo.getOrderIndex()));
        log.info("WeekPlanController.createPlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/weeks/{weekNo} — 更新周计划（管理端，教师或超管）
     */
    @PutMapping("/{weekNo}")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> updatePlan(@PathVariable Integer weekNo, @RequestBody WeekPlanSaveVo vo) {
        log.info("WeekPlanController.updatePlan 事件流: 进入, weekNo=" + weekNo + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        result = Result.success("周计划更新成功", weekPlanService.updatePlan(weekNo, vo.getWeekTitle(), vo.getDescription(), vo.getOrderIndex()));
        log.info("WeekPlanController.updatePlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/weeks/{weekNo} — 删除周计划及其子任务（管理端，超管）
     */
    @DeleteMapping("/{weekNo}")
    @RequireRole({3})
    public Result<Void> deletePlan(@PathVariable Integer weekNo) {
        log.info("WeekPlanController.deletePlan 事件流: 进入, weekNo=" + weekNo);
        Result<Void> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        weekPlanService.deletePlan(weekNo);
        result = Result.success("周计划已删除", null);
        log.info("WeekPlanController.deletePlan 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/weeks/{weekNo}/subtasks — 批量覆盖某周子任务（管理端，教师或超管）
     */
    @PutMapping("/{weekNo}/subtasks")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> saveSubtasks(@PathVariable Integer weekNo, @RequestBody WeekSubtaskBatchVo vo) {
        log.info("WeekPlanController.saveSubtasks 事件流: 进入, weekNo=" + weekNo + ", 子任务数=" + (vo.getSubtasks() == null ? 0 : vo.getSubtasks().size()));
        Result<Map<String, Object>> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        List<Map<String, Object>> items = new ArrayList<>();
        if (vo.getSubtasks() != null) {
            for (WeekSubtaskSaveVo st : vo.getSubtasks()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("subtaskType", st.getSubtaskType());
                item.put("title", st.getTitle());
                item.put("content", st.getContent());
                item.put("required", st.getRequired());
                items.add(item);
            }
        }
        result = Result.success("子任务保存成功", weekPlanService.saveSubtasks(weekNo, items));
        log.info("WeekPlanController.saveSubtasks 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/weeks/subtasks/{subtaskId} — 删除单个子任务（管理端，教师或超管）
     */
    @DeleteMapping("/subtasks/{subtaskId}")
    @RequireRole({2, 3})
    public Result<Void> deleteSubtask(@PathVariable Integer subtaskId) {
        log.info("WeekPlanController.deleteSubtask 事件流: 进入, subtaskId=" + subtaskId);
        Result<Void> result; // 事件流日志临时变量
        getCurrentUserId(); // 登录校验
        weekPlanService.deleteSubtask(subtaskId);
        result = Result.success("子任务已删除", null);
        log.info("WeekPlanController.deleteSubtask 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前登录用户ID, 未登录抛 401
     */
    private Integer getCurrentUserId() {
        log.info("WeekPlanController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            log.warn("WeekPlanController.getCurrentUserId 事件流: 未认证");
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("WeekPlanController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
