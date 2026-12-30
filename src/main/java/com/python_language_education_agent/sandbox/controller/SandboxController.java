package com.python_language_education_agent.sandbox.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.sandbox.entity.SandboxRun;
import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import com.python_language_education_agent.sandbox.entity.vo.CodeCheckVo;
import com.python_language_education_agent.sandbox.entity.vo.RunCodeVo;
import com.python_language_education_agent.sandbox.entity.vo.SyntaxUnitSaveVo;
import com.python_language_education_agent.sandbox.entity.vo.VerifyCodeVo;
import com.python_language_education_agent.sandbox.service.SandboxService;
import com.python_language_education_agent.sandbox.service.ToolWhitelistService;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.session.service.LearningSessionService;
import com.python_language_education_agent.session.entity.LearningSession;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 代码沙箱控制器：代码提交运行 / 语法单元讲解 / 微任务验收
 */
@RestController
@RequestMapping("/api/sandbox")
@Slf4j
public class SandboxController {

    private final SandboxService service;
    private final LearningSessionService sessionService;
    private final ToolWhitelistService whitelistService;

    public SandboxController(SandboxService service, LearningSessionService sessionService, ToolWhitelistService whitelistService) {
        this.service = service;
        this.sessionService = sessionService;
        this.whitelistService = whitelistService;
    }

    /**
     * 提交代码运行
     */
    @PostMapping("/run")
    public Result<Map<String, Object>> runCode(@RequestBody RunCodeVo vo) {
        log.info("SandboxController.runCode 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();

        // 会话由后端自动定位，前端无需传 sessionId
        LearningSession active = sessionService.resolveActiveSession(userId);
        SandboxRun run = service.submitCode(active.getSessionId(), userId, vo.getCode(), vo.getUnitId(), vo.getQuestionId());
        result = Result.success("代码已执行", toMap(run));
        log.info("SandboxController.runCode 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 运行记录详情
     */
    @GetMapping("/runs/{runId}")
    public Result<Map<String, Object>> getRun(@PathVariable Integer runId) {
        log.info("SandboxController.getRun 事件流: 进入, runId=" + runId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        SandboxRun run = service.getRun(runId);
        result = Result.success(toMap(run));
        log.info("SandboxController.getRun 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 当前用户活跃会话的运行记录（后端自动定位，无需前端传 sessionId）
     */
    @GetMapping("/runs/session/current")
    public Result<List<Map<String, Object>>> getCurrentSessionRuns() {
        log.info("SandboxController.getCurrentSessionRuns 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        LearningSession active = sessionService.resolveActiveSession(userId);
        List<SandboxRun> runs = service.getSessionRuns(active.getSessionId());
        result = Result.success(runs.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("SandboxController.getCurrentSessionRuns 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 我的运行记录
     */
    @GetMapping("/runs/me")
    public Result<List<Map<String, Object>>> getMyRuns() {
        log.info("SandboxController.getMyRuns 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        List<SandboxRun> runs = service.getUserRuns(userId);
        result = Result.success(runs.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("SandboxController.getMyRuns 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 语法单元列表
     */
    @GetMapping("/units")
    public Result<List<Map<String, Object>>> listUnits() {
        log.info("SandboxController.listUnits 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<SyntaxUnit> units = service.listUnits();
        result = Result.success(units.stream().map(this::toUnitMap).collect(Collectors.toList()));
        log.info("SandboxController.listUnits 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 语法单元讲解（lecture_card / micro_tasks / test_cases）
     */
    @GetMapping("/units/{unitId}")
    public Result<Map<String, Object>> getUnit(@PathVariable Integer unitId) {
        log.info("SandboxController.getUnit 事件流: 进入, unitId=" + unitId);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(service.getUnitLecture(unitId));
        log.info("SandboxController.getUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 微任务验收：执行 test_cases 判定
     */
    @PostMapping("/units/{unitId}/verify")
    public Result<Map<String, Object>> verifyMicroTask(@PathVariable Integer unitId, @RequestBody VerifyCodeVo vo) {
        log.info("SandboxController.verifyMicroTask 事件流: 进入, unitId=" + unitId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(service.verifyMicroTask(unitId, vo.getCode()));
        log.info("SandboxController.verifyMicroTask 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/sandbox/units — 创建语法单元（超管）
     */
    @PostMapping("/units")
    @RequireRole({3})
    public Result<Map<String, Object>> createUnit(@RequestBody SyntaxUnitSaveVo vo) {
        log.info("SandboxController.createUnit 事件流: 进入, unitName=" + vo.getUnitName());
        Result<Map<String, Object>> result; // 事件流日志临时变量
        SyntaxUnit unit = service.createUnit(vo.getUnitName(), vo.getLectureCard(), vo.getMicroTasks(), vo.getTestCases(), vo.getOrderIndex());
        result = Result.success("语法单元创建成功", toUnitMap(unit));
        log.info("SandboxController.createUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * PUT /api/sandbox/units/{unitId} — 更新语法单元（超管）
     */
    @PutMapping("/units/{unitId}")
    @RequireRole({3})
    public Result<Map<String, Object>> updateUnit(@PathVariable Integer unitId, @RequestBody SyntaxUnitSaveVo vo) {
        log.info("SandboxController.updateUnit 事件流: 进入, unitId=" + unitId + ", unitName=" + vo.getUnitName());
        Result<Map<String, Object>> result; // 事件流日志临时变量
        SyntaxUnit unit = service.updateUnit(unitId, vo.getUnitName(), vo.getLectureCard(), vo.getMicroTasks(), vo.getTestCases(), vo.getOrderIndex());
        result = Result.success("语法单元更新成功", toUnitMap(unit));
        log.info("SandboxController.updateUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * DELETE /api/sandbox/units/{unitId} — 删除语法单元（超管）
     */
    @DeleteMapping("/units/{unitId}")
    @RequireRole({3})
    public Result<Void> deleteUnit(@PathVariable Integer unitId) {
        log.info("SandboxController.deleteUnit 事件流: 进入, unitId=" + unitId);
        Result<Void> result; // 事件流日志临时变量
        service.deleteUnit(unitId);
        result = Result.success("语法单元已删除", null);
        log.info("SandboxController.deleteUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/sandbox/check — 代码安全检查(白名单拦截)
     * 静态分析代码, 检测网络/文件写/进程启动等越权调用, 违规写入审计表
     */
    @PostMapping("/check")
    public Result<Map<String, Object>> checkCode(@RequestBody CodeCheckVo vo) {
        log.info("SandboxController.checkCode 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();
        result = Result.success("代码安全检查完成", whitelistService.checkCode(vo.getCode(), userId));
        log.info("SandboxController.checkCode 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/sandbox/check/stats — 拦截统计
     * 教师(role=2)/超管(role=3)可查看全部, 学生只看自己
     */
    @GetMapping("/check/stats")
    public Result<Map<String, Object>> getCheckStats() {
        log.info("SandboxController.getCheckStats 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        UserContext.CurrentUser user = getCurrentUserOrThrow();
        Integer role = user.getRole();
        Integer userId; // 事件流日志临时变量
        if (role != null && (role == 2 || role == 3)) {
            userId = null; // 教师/超管查看全部
        } else {
            userId = user.getUserId(); // 学生看自己
        }
        result = Result.success(whitelistService.getInterceptStats(userId));
        log.info("SandboxController.getCheckStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * GET /api/sandbox/check/verify — 白名单验证(教师/超管)
     * 构造3类越权测试代码, 验证全部被拦截
     */
    @GetMapping("/check/verify")
    @RequireRole({2, 3})
    public Result<Map<String, Object>> verifyWhitelist() {
        log.info("SandboxController.verifyWhitelist 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        result = Result.success(whitelistService.verifyWhitelist());
        log.info("SandboxController.verifyWhitelist 事件流: 返回, 结果: " + result);
        return result;
    }

    private UserContext.CurrentUser getCurrentUserOrThrow() {
        log.info("SandboxController.getCurrentUserOrThrow 事件流: 进入");
        UserContext.CurrentUser result; // 事件流日志临时变量
        result = UserContext.getCurrentUser();
        if (result == null) {
            throw new BusinessException(401, "未认证");
        }
        log.info("SandboxController.getCurrentUserOrThrow 事件流: 返回, 结果: " + result);
        return result;
    }

    private Integer getCurrentUserId() {
        log.info("SandboxController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = getCurrentUserOrThrow();
        result = user.getUserId();
        log.info("SandboxController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    private Map<String, Object> toMap(SandboxRun run) {
        log.info("SandboxController.toMap 事件流: 进入, run=" + run);
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new HashMap<>();
        map.put("runId", run.getRunId());
        map.put("sessionId", run.getSessionId());
        map.put("userId", run.getUserId());
        map.put("questionId", run.getQuestionId());
        map.put("unitId", run.getUnitId());
        map.put("codeContent", run.getCodeContent());
        map.put("stdout", run.getStdout());
        map.put("stderr", run.getStderr());
        map.put("traceback", run.getTraceback());
        map.put("status", run.getStatus());
        map.put("runTime", run.getRunTime());
        result = map;
        log.info("SandboxController.toMap 事件流: 返回, 结果: " + result);
        return result;
    }

    private Map<String, Object> toUnitMap(SyntaxUnit unit) {
        log.info("SandboxController.toUnitMap 事件流: 进入, unit=" + unit);
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new HashMap<>();
        map.put("unitId", unit.getUnitId());
        map.put("unitName", unit.getUnitName());
        map.put("orderIndex", unit.getOrderIndex());
        result = map;
        log.info("SandboxController.toUnitMap 事件流: 返回, 结果: " + result);
        return result;
    }
}