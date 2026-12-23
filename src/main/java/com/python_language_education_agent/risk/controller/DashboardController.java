package com.python_language_education_agent.risk.controller;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.risk.service.DashboardService;
import com.python_language_education_agent.session.entity.LearningSession;
import com.python_language_education_agent.session.service.LearningSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 看板聚合接口（B-05 外环干预侧看板）
 * <p>
 * /errors、/suggestions、/full 三个接口兼顾学生与教师两种身份：
 * 学生只能查自己；教师（角色 2/3）可传 studentId 查任意学生，
 * 其中 /errors 与 /suggestions 的教师模式允许 studentId 为空（查全部）。
 * /risk-students 为教师专用接口。
 */
@RestController
@RequestMapping("/api/dashboard")
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;
    private final LearningSessionService sessionService;

    public DashboardController(DashboardService dashboardService, LearningSessionService sessionService) {
        this.dashboardService = dashboardService;
        this.sessionService = sessionService;
    }

    /**
     * GET /api/dashboard/errors — 学生错因分布
     * <p>
     * 学生模式：后端 resolveActiveSession 取当前用户，查自己的错因分布。
     * 教师模式：传 studentId 查指定学生；不传则查全部学生（教师全局看板）。
     */
    @GetMapping("/errors")
    public Result<Map<String, Object>> errorDistribution(@RequestParam(required = false) Integer studentId) {
        log.info("DashboardController.errorDistribution 事件流: 进入, studentId=" + studentId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        UserContext.CurrentUser user = requireCurrentUser();

        if (isTeacher(user)) {
            // 教师模式：studentId 为空则统计全部学生
            result = Result.success(dashboardService.errorTypeDistribution(studentId));
        } else {
            // 学生模式：查自己
            LearningSession session = sessionService.resolveActiveSession(user.getUserId());
            result = Result.success(dashboardService.errorTypeDistribution(session.getUserId()));
        }
        log.info("DashboardController.errorDistribution 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/dashboard/risk-students — 风险学生排序（教师专用，角色 2/3）
     */
    @GetMapping("/risk-students")
    @RequireRole({2, 3})
    public Result<List<Map<String, Object>>> riskStudents() {
        log.info("DashboardController.riskStudents 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        result = Result.success(dashboardService.riskStudentRanking());
        log.info("DashboardController.riskStudents 事件流: 返回, 结果条数: " + result.getData().size());
        return result;
    }

    /**
     * GET /api/dashboard/suggestions — 干预建议
     * <p>
     * 学生模式：查自己的干预建议。
     * 教师模式：传 studentId 查指定学生；不传则报错（干预建议必须指定学生）。
     */
    @GetMapping("/suggestions")
    public Result<List<Map<String, Object>>> suggestions(@RequestParam(required = false) Integer studentId) {
        log.info("DashboardController.suggestions 事件流: 进入, studentId=" + studentId);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        UserContext.CurrentUser user = requireCurrentUser();

        Integer targetStudentId;
        if (isTeacher(user)) {
            if (studentId == null) {
                throw new BusinessException("教师查询干预建议必须指定 studentId");
            }
            targetStudentId = studentId;
        } else {
            // 学生模式：查自己
            LearningSession session = sessionService.resolveActiveSession(user.getUserId());
            targetStudentId = session.getUserId();
        }
        result = Result.success(dashboardService.interventionSuggestions(targetStudentId));
        log.info("DashboardController.suggestions 事件流: 返回, 结果条数: " + result.getData().size());
        return result;
    }

    /**
     * GET /api/dashboard/full — 完整聚合看板
     * <p>
     * 学生模式：查自己的完整看板。
     * 教师模式：传 studentId 查指定学生；不传则报错（完整看板必须指定学生）。
     */
    @GetMapping("/full")
    public Result<Map<String, Object>> full(@RequestParam(required = false) Integer studentId) {
        log.info("DashboardController.full 事件流: 进入, studentId=" + studentId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        UserContext.CurrentUser user = requireCurrentUser();

        Integer targetStudentId;
        if (isTeacher(user)) {
            if (studentId == null) {
                throw new BusinessException("教师查看完整看板必须指定 studentId");
            }
            targetStudentId = studentId;
        } else {
            // 学生模式：查自己
            LearningSession session = sessionService.resolveActiveSession(user.getUserId());
            targetStudentId = session.getUserId();
        }
        result = Result.success(dashboardService.fullDashboard(targetStudentId));
        log.info("DashboardController.full 事件流: 返回, 结果: " + result);
        return result;
    }

    /** 获取当前用户，未登录抛 401 */
    private UserContext.CurrentUser requireCurrentUser() {
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未登录");
        }
        return user;
    }

    /** 是否教师/超管角色（1=学生, 2=教师, 3=超管） */
    private boolean isTeacher(UserContext.CurrentUser user) {
        Integer role = user.getRole();
        return role != null && (role == 2 || role == 3);
    }
}
