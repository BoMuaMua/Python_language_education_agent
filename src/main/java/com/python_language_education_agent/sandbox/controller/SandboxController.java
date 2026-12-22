package com.python_language_education_agent.sandbox.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.sandbox.entity.SandboxRun;
import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import com.python_language_education_agent.sandbox.entity.vo.RunCodeVo;
import com.python_language_education_agent.sandbox.entity.vo.VerifyCodeVo;
import com.python_language_education_agent.sandbox.mapper.SyntaxUnitMapper;
import com.python_language_education_agent.sandbox.service.SandboxService;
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
    private final SyntaxUnitMapper unitMapper;

    public SandboxController(SandboxService service, SyntaxUnitMapper unitMapper) {
        this.service = service;
        this.unitMapper = unitMapper;
    }

    /**
     * 提交代码运行
     */
    @PostMapping("/run")
    public Result<Map<String, Object>> runCode(@RequestBody RunCodeVo vo) {
        log.info("SandboxController.runCode 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Integer userId = getCurrentUserId();

        SandboxRun run = service.submitCode(vo.getSessionId(), userId, vo.getCode(), vo.getUnitId(), vo.getQuestionId());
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
     * 会话运行记录
     */
    @GetMapping("/runs/session/{sessionId}")
    public Result<List<Map<String, Object>>> getSessionRuns(@PathVariable String sessionId) {
        log.info("SandboxController.getSessionRuns 事件流: 进入, sessionId=" + sessionId);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<SandboxRun> runs = service.getSessionRuns(sessionId);
        result = Result.success(runs.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("SandboxController.getSessionRuns 事件流: 返回, 结果: " + result);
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
        List<SyntaxUnit> units = unitMapper.findAll();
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

    private Integer getCurrentUserId() {
        log.info("SandboxController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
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