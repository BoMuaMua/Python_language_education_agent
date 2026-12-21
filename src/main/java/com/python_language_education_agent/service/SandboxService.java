package com.python_language_education_agent.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.SandboxRun;
import com.python_language_education_agent.entity.SyntaxUnit;
import com.python_language_education_agent.mapper.SandboxRunMapper;
import com.python_language_education_agent.mapper.SyntaxUnitMapper;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 代码沙箱服务：提交代码 → 执行 → stdout/stderr/traceback 回写
 */
@Service
public class SandboxService {

    private final SandboxRunMapper runMapper;
    private final SyntaxUnitMapper unitMapper;

    public SandboxService(SandboxRunMapper runMapper, SyntaxUnitMapper unitMapper) {
        this.runMapper = runMapper;
        this.unitMapper = unitMapper;
    }

    /**
     * 提交代码运行（沙箱执行）
     *
     * @param sessionId  会话号
     * @param userId     用户 ID
     * @param code       代码内容
     * @param unitId     语法单元 ID（可空）
     * @param questionId 题目 ID（可空）
     * @return 运行记录
     */
    public SandboxRun submitCode(String sessionId, Integer userId, String code, Integer unitId, Integer questionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new BusinessException("会话号不能为空");
        }
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        if (code == null || code.isBlank()) {
            throw new BusinessException("代码内容不能为空");
        }

        SandboxRun run = new SandboxRun();
        run.setSessionId(sessionId);
        run.setUserId(userId);
        run.setCodeContent(code);
        run.setUnitId(unitId);
        run.setQuestionId(questionId);
        run.setStatus(0); // 待运行

        Integer runId = runMapper.insert(run);
        run = runMapper.findByRunId(runId);

        // 执行代码
        executeCode(run);
        return runMapper.findByRunId(runId);
    }

    /**
     * 执行代码（本地 Python 沙箱）
     */
    private void executeCode(SandboxRun run) {
        try {
            ProcessBuilder pb = new ProcessBuilder("python", "-c", run.getCodeContent());
            pb.redirectErrorStream(false);
            Process process = pb.start();

            StringBuilder stdout = new StringBuilder();
            StringBuilder stderr = new StringBuilder();

            try (BufferedReader outReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                 BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = outReader.readLine()) != null) {
                    stdout.append(line).append("\n");
                }
                while ((line = errReader.readLine()) != null) {
                    stderr.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                run.setStatus(3); // 超时
                run.setStdout(stdout.toString());
                run.setStderr("执行超时");
            } else if (process.exitValue() == 0) {
                run.setStatus(1); // 成功
                run.setStdout(stdout.toString());
                run.setStderr(stderr.toString());
            } else {
                run.setStatus(2); // 失败
                run.setStdout(stdout.toString());
                run.setStderr(stderr.toString());
                run.setTraceback(extractTraceback(stderr.toString()));
            }
        } catch (Exception e) {
            run.setStatus(2);
            run.setStderr("执行异常: " + e.getMessage());
            run.setTraceback(e.toString());
        }

        runMapper.update(run);
    }

    /**
     * 从 stderr 提取 traceback
     */
    private String extractTraceback(String stderr) {
        if (stderr == null || !stderr.contains("Traceback")) {
            return null;
        }
        int idx = stderr.indexOf("Traceback");
        return stderr.substring(idx);
    }

    /**
     * 获取运行记录详情
     */
    public SandboxRun getRun(Integer runId) {
        SandboxRun run = runMapper.findByRunId(runId);
        if (run == null) {
            throw new BusinessException(404, "运行记录不存在");
        }
        return run;
    }

    /**
     * 按会话查询运行记录
     */
    public List<SandboxRun> getSessionRuns(String sessionId) {
        return runMapper.findBySessionId(sessionId);
    }

    /**
     * 按用户查询运行记录
     */
    public List<SandboxRun> getUserRuns(Integer userId) {
        return runMapper.findByUserId(userId);
    }

    /**
     * 语法单元讲解：读取 lecture_card / micro_tasks / test_cases
     */
    public Map<String, Object> getUnitLecture(Integer unitId) {
        SyntaxUnit unit = unitMapper.findByUnitId(unitId);
        if (unit == null) {
            throw new BusinessException(404, "语法单元不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("unitId", unit.getUnitId());
        result.put("unitName", unit.getUnitName());
        result.put("lectureCard", unit.getLectureCard());
        result.put("microTasks", unit.getMicroTasks());
        result.put("testCases", unit.getTestCases());
        result.put("orderIndex", unit.getOrderIndex());
        return result;
    }

    /**
     * 微任务验收：执行 test_cases 判定结果
     * testCases 格式: [{"input": "...", "expected": "..."}]
     */
    public Map<String, Object> verifyMicroTask(Integer unitId, String code) {
        SyntaxUnit unit = unitMapper.findByUnitId(unitId);
        if (unit == null) {
            throw new BusinessException(404, "语法单元不存在");
        }
        if (code == null || code.isBlank()) {
            throw new BusinessException("代码内容不能为空");
        }

        List<Map<String, Object>> cases = parseTestCases(unit.getTestCases());
        if (cases.isEmpty()) {
            throw new BusinessException("该语法单元暂无测试用例");
        }

        List<Map<String, Object>> results = new ArrayList<>();
        int passed = 0;

        for (Map<String, Object> testCase : cases) {
            String input = (String) testCase.get("input");
            String expected = (String) testCase.get("expected");

            Map<String, Object> result = new HashMap<>();
            result.put("input", input);
            result.put("expected", expected);

            try {
                // 执行用户代码，与用例期望输出比对
                ProcessBuilder pb = new ProcessBuilder("python", "-c", code);
                Process process = pb.start();

                StringBuilder stdout = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        stdout.append(line).append("\n");
                    }
                }

                boolean finished = process.waitFor(10, TimeUnit.SECONDS);
                String actual = stdout.toString().trim();

                if (!finished) {
                    process.destroyForcibly();
                    result.put("passed", false);
                    result.put("actual", "超时");
                } else if (expected != null && expected.trim().equals(actual)) {
                    result.put("passed", true);
                    result.put("actual", actual);
                    passed++;
                } else {
                    result.put("passed", false);
                    result.put("actual", actual);
                }
            } catch (Exception e) {
                result.put("passed", false);
                result.put("actual", "异常: " + e.getMessage());
            }

            results.add(result);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("unitId", unitId);
        summary.put("unitName", unit.getUnitName());
        summary.put("total", cases.size());
        summary.put("passed", passed);
        summary.put("failed", cases.size() - passed);
        summary.put("allPassed", passed == cases.size());
        summary.put("results", results);
        return summary;
    }

    /**
     * 解析测试用例 JSON（简单解析，不引入额外依赖）
     */
    private List<Map<String, Object>> parseTestCases(String testCasesJson) {
        List<Map<String, Object>> cases = new ArrayList<>();
        if (testCasesJson == null || testCasesJson.isBlank()) {
            return cases;
        }

        // 简单解析 [{"input":"...","expected":"..."}, ...]
        try {
            String cleaned = testCasesJson.trim();
            if (cleaned.startsWith("[")) cleaned = cleaned.substring(1);
            if (cleaned.endsWith("]")) cleaned = cleaned.substring(0, cleaned.length() - 1);

            String[] items = cleaned.split("\\}\\s*,\\s*\\{");
            for (String item : items) {
                item = item.replaceAll("[{}]", "").trim();
                Map<String, Object> map = new HashMap<>();
                String[] pairs = item.split(",");
                for (String pair : pairs) {
                    String[] kv = pair.split(":", 2);
                    if (kv.length == 2) {
                        String key = kv[0].trim().replaceAll("\"", "");
                        String value = kv[1].trim().replaceAll("\"", "");
                        map.put(key, value);
                    }
                }
                if (!map.isEmpty()) {
                    cases.add(map);
                }
            }
        } catch (Exception e) {
            // 解析失败返回空列表
        }

        return cases;
    }
}