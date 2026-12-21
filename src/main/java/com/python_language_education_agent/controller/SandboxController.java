package com.python_language_education_agent.controller;

import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.SandboxRun;
import com.python_language_education_agent.entity.SyntaxUnit;
import com.python_language_education_agent.mapper.SyntaxUnitMapper;
import com.python_language_education_agent.service.SandboxService;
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
public class SandboxController {

    private final SandboxService service;
    private final SyntaxUnitMapper unitMapper;

    public SandboxController(SandboxService service, SyntaxUnitMapper unitMapper) {
        this.service = service;
        this.unitMapper = unitMapper;
    }

    /**
     * 提交代码运行
     */
    @PostMapping("/run")
    public Result<Map<String, Object>> runCode(@RequestBody Map<String, Object> request) {
        Integer userId = getCurrentUserId();
        String sessionId = (String) request.get("sessionId");
        String code = (String) request.get("code");
        Integer unitId = request.get("unitId") != null ? Integer.valueOf(request.get("unitId").toString()) : null;
        Integer questionId = request.get("questionId") != null ? Integer.valueOf(request.get("questionId").toString()) : null;

        SandboxRun run = service.submitCode(sessionId, userId, code, unitId, questionId);
        return Result.success("代码已执行", toMap(run));
    }

    /**
     * 运行记录详情
     */
    @GetMapping("/runs/{runId}")
    public Result<Map<String, Object>> getRun(@PathVariable Integer runId) {
        SandboxRun run = service.getRun(runId);
        return Result.success(toMap(run));
    }

    /**
     * 会话运行记录
     */
    @GetMapping("/runs/session/{sessionId}")
    public Result<List<Map<String, Object>>> getSessionRuns(@PathVariable String sessionId) {
        List<SandboxRun> runs = service.getSessionRuns(sessionId);
        return Result.success(runs.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 我的运行记录
     */
    @GetMapping("/runs/me")
    public Result<List<Map<String, Object>>> getMyRuns() {
        Integer userId = getCurrentUserId();
        List<SandboxRun> runs = service.getUserRuns(userId);
        return Result.success(runs.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /**
     * 语法单元列表
     */
    @GetMapping("/units")
    public Result<List<Map<String, Object>>> listUnits() {
        List<SyntaxUnit> units = unitMapper.findAll();
        return Result.success(units.stream().map(this::toUnitMap).collect(Collectors.toList()));
    }

    /**
     * 语法单元讲解（lecture_card / micro_tasks / test_cases）
     */
    @GetMapping("/units/{unitId}")
    public Result<Map<String, Object>> getUnit(@PathVariable Integer unitId) {
        return Result.success(service.getUnitLecture(unitId));
    }

    /**
     * 微任务验收：执行 test_cases 判定
     */
    @PostMapping("/units/{unitId}/verify")
    public Result<Map<String, Object>> verifyMicroTask(@PathVariable Integer unitId, @RequestBody Map<String, Object> request) {
        String code = (String) request.get("code");
        return Result.success(service.verifyMicroTask(unitId, code));
    }

    private Integer getCurrentUserId() {
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        return user.getUserId();
    }

    private Map<String, Object> toMap(SandboxRun run) {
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
        return map;
    }

    private Map<String, Object> toUnitMap(SyntaxUnit unit) {
        Map<String, Object> map = new HashMap<>();
        map.put("unitId", unit.getUnitId());
        map.put("unitName", unit.getUnitName());
        map.put("orderIndex", unit.getOrderIndex());
        return map;
    }
}
