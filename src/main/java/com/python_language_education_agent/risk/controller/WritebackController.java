package com.python_language_education_agent.risk.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.risk.entity.vo.WritebackCompleteVo;
import com.python_language_education_agent.risk.entity.vo.WritebackCreateVo;
import com.python_language_education_agent.risk.service.WritebackService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 干预回写与效果验证接口
 */
@RestController
@RequestMapping("/api/writeback")
@Slf4j
public class WritebackController {

    private final WritebackService writebackService;

    public WritebackController(WritebackService writebackService) {
        this.writebackService = writebackService;
    }

    /**
     * POST /api/writeback — 创建干预回写（教师/超管）
     */
    @PostMapping
    @RequireRole({2, 3})
    public Result<Map<String, Object>> createWriteback(@RequestBody WritebackCreateVo vo) {
        log.info("WritebackController.createWriteback 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer teacherId = getCurrentUserId();
        result = writebackService.createWriteback(vo.getStudentId(), teacherId, vo.getStrategyAdjust(),
                vo.getStartLevelOverride(), vo.getCheckpointBonus());
        log.info("WritebackController.createWriteback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/writeback/{writebackId}/apply — 应用回写到学生下次会话（教师/超管）
     */
    @PostMapping("/{writebackId}/apply")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> applyWriteback(@PathVariable Integer writebackId) {
        log.info("WritebackController.applyWriteback 事件流: 进入, writebackId=" + writebackId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = writebackService.applyWriteback(writebackId);
        log.info("WritebackController.applyWriteback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/writeback/{writebackId}/complete — 完成回写记录效果（教师/超管）
     */
    @PostMapping("/{writebackId}/complete")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> completeWriteback(@PathVariable Integer writebackId,
                                                          @RequestBody WritebackCompleteVo vo) {
        log.info("WritebackController.completeWriteback 事件流: 进入, writebackId=" + writebackId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = writebackService.completeWriteback(writebackId, vo.getAfterRiskScore(), vo.getAfterPassRate());
        log.info("WritebackController.completeWriteback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/writeback/student/{studentId} — 学生回写历史（教师或本人可查看）
     */
    @GetMapping("/student/{studentId}")
    public Result<Map<String, Object>> getStudentWritebackHistory(@PathVariable Integer studentId) {
        log.info("WritebackController.getStudentWritebackHistory 事件流: 进入, studentId=" + studentId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        // 教师或超管可查看任意学生，学生仅可查看自己
        checkStudentAccess(studentId);
        result = Result.success(writebackService.getStudentWritebackHistory(studentId));
        log.info("WritebackController.getStudentWritebackHistory 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/writeback/student/{studentId}/advice — 获取未应用回写的建议（学生可用）
     */
    @GetMapping("/student/{studentId}/advice")
    public Result<Map<String, Object>> getStudentWritebackAdvice(@PathVariable Integer studentId) {
        log.info("WritebackController.getStudentWritebackAdvice 事件流: 进入, studentId=" + studentId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        // 学生可用此接口获取下次会话的建议
        result = Result.success(writebackService.getStudentWritebackAdvice(studentId));
        log.info("WritebackController.getStudentWritebackAdvice 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/writeback/comparison — 干预前后对比表（教师/超管）
     */
    @GetMapping("/comparison")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> getComparisonTable() {
        log.info("WritebackController.getComparisonTable 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer teacherId = getCurrentUserId();
        result = Result.success(writebackService.getComparisonTable(teacherId));
        log.info("WritebackController.getComparisonTable 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 检查学生数据访问权限：教师或超管可访问任意学生，学生仅可访问自己
     */
    private void checkStudentAccess(Integer studentId) {
        log.info("WritebackController.checkStudentAccess 事件流: 进入, studentId=" + studentId);
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        // 教师(role=2)或超管(role=3)可访问任意学生
        if (user.getRole() != null && (user.getRole() == 2 || user.getRole() == 3)) {
            return;
        }
        // 学生(role=1)仅可访问自己的数据
        if (!user.getUserId().equals(studentId)) {
            throw new BusinessException(403, "无权查看其他学生的数据");
        }
        log.info("WritebackController.checkStudentAccess 事件流: 返回, 权限校验通过");
    }

    /**
     * 获取当前登录用户 ID
     */
    private Integer getCurrentUserId() {
        log.info("WritebackController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        result = user.getUserId();
        log.info("WritebackController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }
}
