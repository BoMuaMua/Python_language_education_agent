package com.python_language_education_agent.sandbox.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.python_language_education_agent.common.redis.CacheKeys;
import com.python_language_education_agent.common.redis.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.sandbox.entity.SandboxRun;
import com.python_language_education_agent.sandbox.entity.SyntaxUnit;
import com.python_language_education_agent.sandbox.mapper.SandboxRunMapper;
import com.python_language_education_agent.sandbox.mapper.SyntaxUnitMapper;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * 代码沙箱服务：提交代码 → 执行 → stdout/stderr/traceback 回写
 * <p>
 * 沙箱加固: 代码写入临时目录 main.py 执行(不在服务端进程内 -c 拼接),
 * 输出截断(stdout≤10000字符, stderr≤5000字符), 8 秒超时强制销毁,
 * 环境变量剔除敏感键, 失败时经 TracebackParser 生成结构化 JSON traceback。
 */
@Service
@Slf4j
public class SandboxService {

    /** 事件流日志临时变量: stdout 累积上限(字符) */
    private static final int STDOUT_MAX_CHARS = 10000;
    /** 事件流日志临时变量: stderr 累积上限(字符) */
    private static final int STDERR_MAX_CHARS = 5000;
    /** 事件流日志临时变量: 执行超时(秒) */
    private static final int EXEC_TIMEOUT_SECONDS = 8;
    /** 事件流日志临时变量: 输出截断标记 */
    private static final String TRUNCATED_MARK = "\n...[输出已截断]";
    /** Python 解释器候选: 依次探测, 首个可执行的生效(兼容只有 python3 或只有 python 的服务器) */
    private static final String[] PYTHON_CANDIDATES = { "python", "python3" };

    private final SandboxRunMapper runMapper;
    private final SyntaxUnitMapper unitMapper;
    private final RedisUtil redisUtil;
    private final TracebackParser tracebackParser;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SandboxService(SandboxRunMapper runMapper, SyntaxUnitMapper unitMapper, RedisUtil redisUtil, TracebackParser tracebackParser) {
        this.runMapper = runMapper;
        this.unitMapper = unitMapper;
        this.redisUtil = redisUtil;
        this.tracebackParser = tracebackParser;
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
    public SandboxRun submitCode(Integer sessionId, Integer userId, String code, Integer unitId, Integer questionId) {
        log.info("SandboxService.submitCode 事件流: 进入, sessionId=" + sessionId + ", userId=" + userId + ", code=[已脱敏], unitId=" + unitId + ", questionId=" + questionId);
        SandboxRun result; // 事件流日志临时变量
        if (sessionId == null) {
            throw new BusinessException("会话ID不能为空");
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
        result = runMapper.findByRunId(runId);
        // 写操作：废弃该会话与该用户的运行记录列表缓存，防止脏数据
        redisUtil.evict(CacheKeys.sandboxSession(sessionId));
        redisUtil.evict(CacheKeys.sandboxUser(userId));
        log.info("SandboxService.submitCode 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 执行代码（本地 Python 沙箱）
     * 沙箱加固: 临时目录写入 main.py → ProcessBuilder 执行 → 8 秒超时 → 输出截断 → finally 删除临时目录
     */
    private void executeCode(SandboxRun run) {
        log.info("SandboxService.executeCode 事件流: 进入, runId=" + run.getRunId());
        Path tempDir = null; // 事件流日志临时变量
        try {
            // 1. 写入临时目录下的 main.py
            tempDir = Files.createTempDirectory("python_sandbox_");
            Path scriptFile = tempDir.resolve("main.py");
            Files.write(scriptFile, run.getCodeContent().getBytes(StandardCharsets.UTF_8));

            // 2. 构建进程: python 临时文件绝对路径, 工作目录为临时目录
            ProcessBuilder pb = new ProcessBuilder(resolvePythonCommand(), scriptFile.toAbsolutePath().toString());
            pb.redirectErrorStream(false);
            pb.directory(tempDir.toFile());
            // 3. 环境变量加固: 剔除含 PASSWORD/SECRET/TOKEN/KEY 的敏感键
            pb.environment().keySet().removeIf(key -> {
                String upperKey = key.toUpperCase();
                return upperKey.contains("PASSWORD") || upperKey.contains("SECRET") || upperKey.contains("TOKEN") || upperKey.contains("KEY");
            });

            Process process = pb.start();

            StringBuilder stdout = new StringBuilder(); // 事件流日志临时变量
            StringBuilder stderr = new StringBuilder(); // 事件流日志临时变量
            boolean stdoutTruncated = false; // 事件流日志临时变量
            boolean stderrTruncated = false; // 事件流日志临时变量

            try (BufferedReader outReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                 BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = outReader.readLine()) != null) {
                    // 达到上限后停止累积但继续读干流, 避免进程写管道阻塞
                    if (stdout.length() < STDOUT_MAX_CHARS) {
                        stdout.append(line).append("\n");
                        if (stdout.length() > STDOUT_MAX_CHARS) {
                            stdoutTruncated = true;
                        }
                    } else {
                        stdoutTruncated = true;
                    }
                }
                while ((line = errReader.readLine()) != null) {
                    if (stderr.length() < STDERR_MAX_CHARS) {
                        stderr.append(line).append("\n");
                        if (stderr.length() > STDERR_MAX_CHARS) {
                            stderrTruncated = true;
                        }
                    } else {
                        stderrTruncated = true;
                    }
                }
            }

            boolean finished = process.waitFor(EXEC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                // 4. 超时: 强制销毁进程并写入超时 traceback
                process.destroyForcibly();
                run.setStatus(3); // 超时
                String stdoutText = stdout.toString() + (stdoutTruncated ? TRUNCATED_MARK : "");
                String stderrText = "执行超时(超过" + EXEC_TIMEOUT_SECONDS + "秒), 可能存在死循环";
                run.setStdout(stdoutText);
                run.setStderr(stderrText);
                Map<String, Object> timeoutInfo = new HashMap<>();
                timeoutInfo.put("errorType", "Timeout");
                timeoutInfo.put("lineNumber", null);
                timeoutInfo.put("message", "执行超时(超过" + EXEC_TIMEOUT_SECONDS + "秒), 可能存在死循环");
                timeoutInfo.put("syntaxUnit", null);
                timeoutInfo.put("suggestion", "代码疑似包含死循环或长时间阻塞, 请检查循环退出条件与输入数据规模");
                run.setTraceback(objectMapper.writeValueAsString(timeoutInfo));
            } else if (process.exitValue() == 0) {
                run.setStatus(1); // 成功
                run.setStdout(stdout.toString() + (stdoutTruncated ? TRUNCATED_MARK : ""));
                run.setStderr(stderr.toString() + (stderrTruncated ? TRUNCATED_MARK : ""));
            } else {
                run.setStatus(2); // 失败
                String stderrText = stderr.toString() + (stderrTruncated ? TRUNCATED_MARK : "");
                run.setStdout(stdout.toString() + (stdoutTruncated ? TRUNCATED_MARK : ""));
                run.setStderr(stderrText);
                // 5. 失败时结构化解析 traceback, 序列化为 JSON 存入 traceback 字段
                Map<String, Object> structured = tracebackParser.parse(stderrText);
                run.setTraceback(objectMapper.writeValueAsString(structured));
            }
        } catch (Exception e) {
            log.error("SandboxService.executeCode 执行出错: " + e.getMessage(), e);
            run.setStatus(2);
            run.setStderr("执行异常: " + e.getMessage());
            try {
                Map<String, Object> errInfo = new HashMap<>();
                errInfo.put("errorType", "Exception");
                errInfo.put("lineNumber", null);
                errInfo.put("message", e.getMessage());
                errInfo.put("syntaxUnit", null);
                errInfo.put("suggestion", "服务端执行环境异常, 请稍后重试或联系管理员");
                run.setTraceback(objectMapper.writeValueAsString(errInfo));
            } catch (Exception ex) {
                log.error("SandboxService.executeCode 序列化异常信息出错: " + ex.getMessage(), ex);
                run.setTraceback(e.toString());
            }
        } finally {
            // 6. 递归删除临时目录
            deleteRecursively(tempDir);
        }

        runMapper.update(run);
    }

    /**
     * 探测可用的 Python 解释器命令: 依次尝试候选(python → python3),
     * 以 --version 探活, 首个可执行的生效; 全部不可用时回退 "python" 由调用方报错。
     * 兼容只装了 python3 的服务器(如 Debian/Ubuntu 容器), 结果缓存避免重复探测。
     */
    private volatile String resolvedPythonCommand;

    private String resolvePythonCommand() {
        if (resolvedPythonCommand != null) {
            return resolvedPythonCommand;
        }
        synchronized (this) {
            if (resolvedPythonCommand != null) {
                return resolvedPythonCommand;
            }
            for (String candidate : PYTHON_CANDIDATES) {
                try {
                    Process probeProcess = new ProcessBuilder(candidate, "--version")
                            .redirectErrorStream(true)
                            .start();
                    if (probeProcess.waitFor(5, TimeUnit.SECONDS) && probeProcess.exitValue() == 0) {
                        resolvedPythonCommand = candidate;
                        log.info("SandboxService.resolvePythonCommand 探测到可用解释器: " + candidate);
                        return resolvedPythonCommand;
                    }
                    probeProcess.destroyForcibly();
                } catch (Exception e) {
                    log.warn("SandboxService.resolvePythonCommand 候选解释器 " + candidate + " 不可用: " + e.getMessage());
                }
            }
            resolvedPythonCommand = PYTHON_CANDIDATES[0];
            log.warn("SandboxService.resolvePythonCommand 未探测到可用 Python, 回退默认: " + resolvedPythonCommand);
            return resolvedPythonCommand;
        }
    }

    /**
     * 递归删除目录及其内容(沙箱临时目录清理)
     */
    private void deleteRecursively(Path dir) {
        if (dir == null) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (Exception e) {
                            log.error("SandboxService.deleteRecursively 删除文件出错: " + e.getMessage(), e);
                        }
                    });
        } catch (Exception e) {
            log.error("SandboxService.deleteRecursively 执行出错: " + e.getMessage(), e);
        }
    }

    /**
     * 从 stderr 提取 traceback（历史遗留方法, 现已由 TracebackParser 结构化解析取代, 不再被调用）
     */
    @SuppressWarnings("unused")
    private String extractTraceback(String stderr) {
        log.info("SandboxService.extractTraceback 事件流: 进入, stderr=" + stderr);
        String result; // 事件流日志临时变量
        if (stderr == null || !stderr.contains("Traceback")) {
            result = null;
            log.info("SandboxService.extractTraceback 事件流: 返回, 结果: " + result);
            return result;
        }
        int idx = stderr.indexOf("Traceback");
        result = stderr.substring(idx);
        log.info("SandboxService.extractTraceback 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取运行记录详情
     */
    public SandboxRun getRun(Integer runId) {
        log.info("SandboxService.getRun 事件流: 进入, runId=" + runId);
        SandboxRun result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sandboxRun(runId);
        SandboxRun cached = redisUtil.getCache(cacheKey, SandboxRun.class);
        if (cached != null) {
            log.info("SandboxService.getRun 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        SandboxRun run = runMapper.findByRunId(runId);
        if (run == null) {
            throw new BusinessException(404, "运行记录不存在");
        }
        redisUtil.putCache(cacheKey, run);
        result = run;
        log.info("SandboxService.getRun 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按会话查询运行记录
     */
    public List<SandboxRun> getSessionRuns(Integer sessionId) {
        log.info("SandboxService.getSessionRuns 事件流: 进入, sessionId=" + sessionId);
        List<SandboxRun> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sandboxSession(sessionId);
        List<SandboxRun> cached = redisUtil.getCache(cacheKey, new TypeReference<List<SandboxRun>>() {});
        if (cached != null) {
            log.info("SandboxService.getSessionRuns 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = runMapper.findBySessionId(sessionId);
        redisUtil.putCache(cacheKey, result);
        log.info("SandboxService.getSessionRuns 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 按用户查询运行记录
     */
    public List<SandboxRun> getUserRuns(Integer userId) {
        log.info("SandboxService.getUserRuns 事件流: 进入, userId=" + userId);
        List<SandboxRun> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sandboxUser(userId);
        List<SandboxRun> cached = redisUtil.getCache(cacheKey, new TypeReference<List<SandboxRun>>() {});
        if (cached != null) {
            log.info("SandboxService.getUserRuns 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = runMapper.findByUserId(userId);
        redisUtil.putCache(cacheKey, result);
        log.info("SandboxService.getUserRuns 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 语法单元讲解：读取 lecture_card / micro_tasks / test_cases
     */
    public Map<String, Object> getUnitLecture(Integer unitId) {
        log.info("SandboxService.getUnitLecture 事件流: 进入, unitId=" + unitId);
        Map<String, Object> __logResult; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        String cacheKey = CacheKeys.sandboxUnit(unitId);
        Map<String, Object> cached = redisUtil.getCache(cacheKey, Map.class);
        if (cached != null) {
            log.info("SandboxService.getUnitLecture 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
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
        redisUtil.putCache(cacheKey, result);
        __logResult = result;
        log.info("SandboxService.getUnitLecture 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }

    /**
     * 微任务验收：执行 test_cases 判定结果
     * testCases 格式: [{"input": "...", "expected": "..."}]
     */
    public Map<String, Object> verifyMicroTask(Integer unitId, String code) {
        log.info("SandboxService.verifyMicroTask 事件流: 进入, unitId=" + unitId + ", code=[已脱敏]");
        Map<String, Object> __logResult; // 事件流日志临时变量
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

        // 先查 Redis 缓存（按单元+代码哈希），命中直接返回；未命中执行验收后写入缓存
        String cacheKey = CacheKeys.sandboxVerify(unitId, sha256Hex(code));
        Map<String, Object> cached = redisUtil.getCache(cacheKey, Map.class);
        if (cached != null) {
            log.info("SandboxService.verifyMicroTask 事件流: 返回, 结果: 缓存命中");
            return cached;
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
                ProcessBuilder pb = new ProcessBuilder(resolvePythonCommand(), "-c", code);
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
                log.error("SandboxService.verifyMicroTask 执行出错: " + e.getMessage(), e);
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
        redisUtil.putCache(cacheKey, summary);
        __logResult = summary;
        log.info("SandboxService.verifyMicroTask 事件流: 返回, 结果: " + __logResult);
        return __logResult;
    }

    /**
     * 语法单元列表（带缓存）
     */
    public List<SyntaxUnit> listUnits() {
        log.info("SandboxService.listUnits 事件流: 进入");
        List<SyntaxUnit> result; // 事件流日志临时变量
        // 先查 Redis 缓存，命中直接返回；未命中查 MySQL 后写入缓存
        List<SyntaxUnit> cached = redisUtil.getCache(CacheKeys.SANDBOX_UNITS, new TypeReference<List<SyntaxUnit>>() {});
        if (cached != null) {
            log.info("SandboxService.listUnits 事件流: 返回, 结果: 缓存命中");
            return cached;
        }
        result = unitMapper.findAll();
        redisUtil.putCache(CacheKeys.SANDBOX_UNITS, result);
        log.info("SandboxService.listUnits 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建语法单元（管理端，废弃缓存）
     */
    public SyntaxUnit createUnit(String unitName, String lectureCard, String microTasks, String testCases, Integer orderIndex) {
        log.info("SandboxService.createUnit 事件流: 进入, unitName=" + unitName + ", orderIndex=" + orderIndex);
        SyntaxUnit result; // 事件流日志临时变量
        if (unitName == null || unitName.isBlank()) {
            throw new BusinessException("单元名称不能为空");
        }
        SyntaxUnit unit = new SyntaxUnit();
        unit.setUnitName(unitName);
        unit.setLectureCard(lectureCard);
        unit.setMicroTasks(microTasks);
        unit.setTestCases(testCases);
        unit.setOrderIndex(orderIndex != null ? orderIndex : 0);
        unitMapper.insert(unit);
        // 写操作：废弃沙箱模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.SANDBOX_PREFIX);
        result = unitMapper.findByUnitId(unit.getUnitId());
        log.info("SandboxService.createUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新语法单元（管理端，废弃缓存）
     */
    public SyntaxUnit updateUnit(Integer unitId, String unitName, String lectureCard, String microTasks, String testCases, Integer orderIndex) {
        log.info("SandboxService.updateUnit 事件流: 进入, unitId=" + unitId + ", unitName=" + unitName);
        SyntaxUnit result; // 事件流日志临时变量
        SyntaxUnit existing = unitMapper.findByUnitId(unitId);
        if (existing == null) {
            throw new BusinessException(404, "语法单元不存在");
        }
        if (unitName != null && !unitName.isBlank()) {
            existing.setUnitName(unitName);
        }
        if (lectureCard != null) {
            existing.setLectureCard(lectureCard);
        }
        if (microTasks != null) {
            existing.setMicroTasks(microTasks);
        }
        if (testCases != null) {
            existing.setTestCases(testCases);
        }
        if (orderIndex != null) {
            existing.setOrderIndex(orderIndex);
        }
        unitMapper.update(existing);
        // 写操作：废弃沙箱模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.SANDBOX_PREFIX);
        result = unitMapper.findByUnitId(unitId);
        log.info("SandboxService.updateUnit 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除语法单元（管理端，废弃缓存）
     */
    public void deleteUnit(Integer unitId) {
        log.info("SandboxService.deleteUnit 事件流: 进入, unitId=" + unitId);
        if (unitId == null) {
            throw new BusinessException("单元 ID 不能为空");
        }
        SyntaxUnit existing = unitMapper.findByUnitId(unitId);
        if (existing == null) {
            throw new BusinessException(404, "语法单元不存在");
        }
        unitMapper.delete(unitId);
        // 写操作：废弃沙箱模块缓存，防止脏数据
        redisUtil.evictByPrefix(CacheKeys.SANDBOX_PREFIX);
        log.info("SandboxService.deleteUnit 事件流: 返回, 结果: 已删除 unitId=" + unitId);
    }

    /**
     * 计算字符串的 SHA-256 十六进制摘要（用于缓存键）
     */
    private String sha256Hex(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            log.error("SandboxService.sha256Hex 执行出错: " + e.getMessage(), e);
            return String.valueOf(text.hashCode());
        }
    }

    /**
     * 解析测试用例 JSON（简单解析，不引入额外依赖）
     */
    private List<Map<String, Object>> parseTestCases(String testCasesJson) {
        log.info("SandboxService.parseTestCases 事件流: 进入, testCasesJson=" + testCasesJson);
        List<Map<String, Object>> result; // 事件流日志临时变量
        List<Map<String, Object>> cases = new ArrayList<>();
        if (testCasesJson == null || testCasesJson.isBlank()) {
            result = cases;
            log.info("SandboxService.parseTestCases 事件流: 返回, 结果: " + result);
            return result;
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
            log.error("SandboxService.parseTestCases 执行出错: " + e.getMessage(), e);
            // 解析失败返回空列表
        }

        result = cases;
        log.info("SandboxService.parseTestCases 事件流: 返回, 结果: " + result);
        return result;
    }
}
