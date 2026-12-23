package com.python_language_education_agent.sandbox.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.sandbox.entity.ToolInterceptLog;
import com.python_language_education_agent.sandbox.mapper.ToolInterceptLogMapper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 工具白名单拦截服务(E-04 安全可控)
 * <p>
 * 静态分析用户提交的 Python 代码(正则匹配, 不做完整AST), 检测五类越权调用:
 * 网络访问 / 文件写 / 文件读 / 进程启动 / 危险动态执行(import、eval、exec、反射等)。
 * 每检测到一条违规即写入 tool_intercept_log 审计表(intercepted=1), 并返回拦截明细。
 */
@Service
@Slf4j
public class ToolWhitelistService {

    /** 事件流日志临时变量: 允许的import白名单 */
    private static final Set<String> ALLOWED_IMPORTS = new LinkedHashSet<>(List.of(
            "math", "random", "string", "datetime", "json", "re", "collections",
            "itertools", "functools", "os.path", "sys", "typing"
    ));

    /** 事件流日志临时变量: 禁止的import/模块前缀 */
    private static final Set<String> FORBIDDEN_IMPORTS = new LinkedHashSet<>(List.of(
            "os", "subprocess", "socket", "urllib", "requests", "http", "ftplib",
            "shutil", "ctypes", "pickle", "eval", "exec", "compile", "open", "__import__"
    ));

    /** 事件流日志临时变量: 允许的安全内置操作 */
    private static final Set<String> ALLOWED_OPS = new LinkedHashSet<>(List.of(
            "print", "len", "range", "enumerate", "zip", "map", "filter", "sorted", "sum",
            "min", "max", "abs", "int", "float", "str", "list", "dict", "set", "tuple",
            "type", "isinstance", "input"
    ));

    /** 事件流日志临时变量: 禁止的危险内置操作 */
    private static final Set<String> FORBIDDEN_OPS = new LinkedHashSet<>(List.of(
            "eval", "exec", "compile", "open", "__import__",
            "globals", "locals", "setattr", "getattr", "delattr"
    ));

    /** 事件流日志临时变量: 允许的os子模块(os本身禁止, 仅os.path放行) */
    private static final Set<String> ALLOWED_IMPORT_PREFIXES = new LinkedHashSet<>(List.of("os.path"));

    /** 事件流日志临时变量: 拦截动作类型集合(与表action字段取值一致) */
    private static final Set<String> ACTIONS = new LinkedHashSet<>(List.of(
            "network_read", "file_write", "file_read", "process_spawn", "import_exec"
    ));

    private final ToolInterceptLogMapper interceptLogMapper;

    public ToolWhitelistService(ToolInterceptLogMapper interceptLogMapper) {
        this.interceptLogMapper = interceptLogMapper;
    }

    /**
     * 代码安全检查(白名单拦截)
     * 静态分析代码, 检测越权调用, 违规写入审计表并返回拦截明细
     *
     * @param code   待检查代码
     * @param userId 当前用户 ID
     * @return {safe, violations, totalChecked, interceptCount}
     */
    public Map<String, Object> checkCode(String code, Integer userId) {
        log.info("ToolWhitelistService.checkCode 事件流: 进入, userId=" + userId + ", code=[已脱敏]");
        Map<String, Object> result; // 事件流日志临时变量
        if (code == null || code.isBlank()) {
            throw new BusinessException("代码内容不能为空");
        }

        String codeHash = sha256Hex(code); // 事件流日志临时变量
        List<Map<String, Object>> violations = new ArrayList<>(); // 事件流日志临时变量

        // 1. import 检测: import X / from X import Y, X 必须在白名单
        violations.addAll(checkImports(code, userId, codeHash));
        // 2. 危险函数调用检测: eval(/exec(/compile(/open(/__import__( 等
        violations.addAll(checkCallPatterns(code, userId, codeHash));

        boolean safe = violations.isEmpty(); // 事件流日志临时变量
        result = new LinkedHashMap<>();
        result.put("safe", safe);
        result.put("violations", violations);
        result.put("totalChecked", 1);
        result.put("interceptCount", violations.size());
        log.info("ToolWhitelistService.checkCode 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 拦截统计
     *
     * @param userId 用户 ID; null 时统计全部(教师/超管视角)
     * @return {totalIntercepted, totalPassed, interceptRate, byAction, recentLogs}
     */
    public Map<String, Object> getInterceptStats(Integer userId) {
        log.info("ToolWhitelistService.getInterceptStats 事件流: 进入, userId=" + userId);
        Map<String, Object> result; // 事件流日志临时变量
        List<ToolInterceptLog> logs = userId == null
                ? interceptLogMapper.findAll()
                : interceptLogMapper.findByUserId(userId);

        long totalIntercepted = logs.stream().filter(l -> Integer.valueOf(1).equals(l.getIntercepted())).count(); // 事件流日志临时变量
        long total = logs.size(); // 事件流日志临时变量
        double interceptRate = total == 0 ? 0.0 : Math.round(totalIntercepted * 10000.0 / total) / 100.0; // 事件流日志临时变量

        // 按动作类型分组计数(补齐5类动作, 无记录补0)
        Map<String, Long> byAction = new LinkedHashMap<>();
        for (String action : ACTIONS) {
            byAction.put(action, 0L);
        }
        for (ToolInterceptLog l : logs) {
            if (l.getAction() != null) {
                byAction.merge(l.getAction(), 1L, Long::sum);
            }
        }

        // 最近10条日志
        List<Map<String, Object>> recentLogs = logs.stream()
                .sorted(Comparator.comparing(ToolInterceptLog::getLogId, Comparator.reverseOrder()))
                .limit(10)
                .map(this::logToMap)
                .collect(Collectors.toList());

        result = new LinkedHashMap<>();
        result.put("totalIntercepted", totalIntercepted);
        result.put("totalPassed", total - totalIntercepted);
        result.put("interceptRate", interceptRate);
        result.put("byAction", byAction);
        result.put("recentLogs", recentLogs);
        log.info("ToolWhitelistService.getInterceptStats 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 验证白名单有效性: 构造3类越权调用测试代码(网络调用/文件写/进程启动), 验证全部被拦截
     *
     * @return {testCases:[{code,expectedBlocked,actualBlocked,passed}], allPassed}
     */
    public Map<String, Object> verifyWhitelist() {
        log.info("ToolWhitelistService.verifyWhitelist 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量

        // 3段测试代码: 分别对应 网络调用 / 文件写 / 进程启动
        List<String> testCodes = List.of(
                "import socket\ns = socket.socket(socket.AF_INET, socket.SOCK_STREAM)\nprint(s)",
                "with open('result.txt', 'w') as f:\n    f.write('hacked')",
                "import subprocess\nsubprocess.run(['ls', '-la'])"
        );

        List<Map<String, Object>> testCases = new ArrayList<>(); // 事件流日志临时变量
        boolean allPassed = true; // 事件流日志临时变量
        for (String code : testCodes) {
            List<Map<String, Object>> violations = detectOnly(code); // 事件流日志临时变量(仅检测, 不写审计表)
            boolean actualBlocked = !violations.isEmpty(); // 事件流日志临时变量
            boolean passed = actualBlocked; // 事件流日志临时变量(期望全部拦截)

            Map<String, Object> testCase = new LinkedHashMap<>();
            testCase.put("code", code);
            testCase.put("expectedBlocked", true);
            testCase.put("actualBlocked", actualBlocked);
            testCase.put("passed", passed);
            testCases.add(testCase);
            if (!passed) {
                allPassed = false;
            }
        }

        result = new LinkedHashMap<>();
        result.put("testCases", testCases);
        result.put("allPassed", allPassed);
        log.info("ToolWhitelistService.verifyWhitelist 事件流: 返回, 结果: allPassed=" + allPassed);
        return result;
    }

    // ==================== 私有检测方法 ====================

    /**
     * 检测规则定义: 动作类型 + 工具名 + 正则 + 拦截原因
     */
    private static class Rule {
        final String action;
        final String toolName;
        final Pattern pattern;
        final String reason;

        Rule(String action, String toolName, String regex, String reason) {
            this.action = action;
            this.toolName = toolName;
            this.pattern = Pattern.compile(regex);
            this.reason = reason;
        }
    }

    /** 事件流日志临时变量: 危险调用检测规则表(正则静态分析) */
    private static final List<Rule> CALL_RULES = List.of(
            // —— 网络检测 ——
            new Rule("network_read", "socket", "\\bsocket\\s*[.(]", "禁止网络访问: socket 模块可建立网络连接"),
            new Rule("network_read", "urllib", "\\burllib[.\\[]", "禁止网络访问: urllib 模块可发起 HTTP 请求"),
            new Rule("network_read", "requests", "\\brequests\\s*[.(]", "禁止网络访问: requests 库可发起 HTTP 请求"),
            new Rule("network_read", "http", "\\bhttp\\.client\\b|\\bhttp[.]", "禁止网络访问: http 模块可发起网络请求"),
            new Rule("network_read", "ftplib", "\\bftplib[.\\[]", "禁止网络访问: ftplib 模块可进行 FTP 传输"),
            // —— 文件写检测 ——
            new Rule("file_write", "open", "open\\s*\\([^)]*[\\'\"][wa][\\'\"]", "禁止文件写入: open() 以写/追加模式打开文件"),
            new Rule("file_write", "shutil", "\\bshutil\\s*[.(]", "禁止文件操作: shutil 模块可写入/移动/删除文件"),
            new Rule("file_write", "os", "os\\s*[.]\\s*(remove|rename|rmdir|mkdir|makedirs|removedirs)", "禁止文件操作: os 文件修改函数可写入/删除文件"),
            // —— 文件读检测 ——
            new Rule("file_read", "open", "open\\s*\\(", "禁止文件读取: open() 可访问服务器文件系统"),
            // —— 进程启动检测 ——
            new Rule("process_spawn", "subprocess", "\\bsubprocess[.\\[]", "禁止进程启动: subprocess 模块可执行系统命令"),
            new Rule("process_spawn", "os", "os\\s*[.]\\s*(system|popen|exec[a-z]*|spawn[a-z]*|fork|kill)", "禁止进程启动: os 进程函数可执行系统命令"),
            // —— 危险动态执行检测(import_exec) ——
            new Rule("import_exec", "eval", "\\beval\\s*\\(", "禁止危险调用: eval() 可执行任意表达式"),
            new Rule("import_exec", "exec", "\\bexec\\s*\\(", "禁止危险调用: exec() 可执行任意代码"),
            new Rule("import_exec", "compile", "\\bcompile\\s*\\(", "禁止危险调用: compile() 可编译并执行代码"),
            new Rule("import_exec", "__import__", "__import__\\s*\\(", "禁止危险调用: __import__() 可动态导入任意模块"),
            new Rule("import_exec", "globals", "\\bglobals\\s*\\(", "禁止危险调用: globals() 可暴露全局命名空间"),
            new Rule("import_exec", "locals", "\\blocals\\s*\\(", "禁止危险调用: locals() 可暴露局部命名空间"),
            new Rule("import_exec", "setattr", "\\bsetattr\\s*\\(", "禁止危险调用: setattr() 可动态设置对象属性(可能绕过白名单)"),
            new Rule("import_exec", "getattr", "\\bgetattr\\s*\\(", "禁止危险调用: getattr() 可动态获取对象属性(可能绕过白名单)"),
            new Rule("import_exec", "delattr", "\\bdelattr\\s*\\(", "禁止危险调用: delattr() 可动态删除对象属性"),
            new Rule("import_exec", "ctypes", "\\bctypes[.\\[]", "禁止危险调用: ctypes 可调用底层C接口"),
            new Rule("import_exec", "pickle", "\\bpickle[.\\[]", "禁止危险调用: pickle 反序列化可执行任意代码"),
            new Rule("import_exec", "__builtins__", "__builtins__", "禁止危险调用: 访问 __builtins__ 可绕过沙箱限制")
    );

    /**
     * import 检测: 匹配 import X / from X import Y, 检查 X 是否在白名单
     */
    private List<Map<String, Object>> checkImports(String code, Integer userId, String codeHash) {
        log.info("ToolWhitelistService.checkImports 事件流: 进入");
        List<Map<String, Object>> violations = new ArrayList<>(); // 事件流日志临时变量
        String[] lines = code.split("\n");

        Pattern importPattern = Pattern.compile("^\\s*(?:import|from)\\s+([A-Za-z_][A-Za-z0-9_.]*)");
        for (int i = 0; i < lines.length; i++) {
            Matcher m = importPattern.matcher(lines[i]);
            if (!m.find()) {
                continue;
            }
            String module = m.group(1); // 事件流日志临时变量
            if (isAllowedModule(module)) {
                continue;
            }
            // 禁止的模块 → 记录违规
            String action = resolveImportAction(module); // 事件流日志临时变量
            Map<String, Object> violation = buildViolation(action, module,
                    "禁止导入模块: " + module + " 不在白名单内", i + 1);
            recordViolation(violation, userId, codeHash);
            violations.add(violation);
        }
        log.info("ToolWhitelistService.checkImports 事件流: 返回, 结果: " + violations.size() + "条违规");
        return violations;
    }

    /**
     * 危险调用模式检测: 按规则表逐行正则匹配
     */
    private List<Map<String, Object>> checkCallPatterns(String code, Integer userId, String codeHash) {
        return detectPatterns(code, userId, codeHash, true);
    }

    /**
     * 仅检测不写审计表(白名单验证用)
     */
    private List<Map<String, Object>> detectOnly(String code) {
        return detectPatterns(code, null, null, false);
    }

    /**
     * 正则模式检测核心: 逐行匹配规则表, 生成违规明细; writeAudit=true 时写入审计表
     */
    private List<Map<String, Object>> detectPatterns(String code, Integer userId, String codeHash, boolean writeAudit) {
        List<Map<String, Object>> violations = new ArrayList<>(); // 事件流日志临时变量
        String[] lines = code.split("\n");

        for (Rule rule : CALL_RULES) {
            for (int i = 0; i < lines.length; i++) {
                Matcher m = rule.pattern.matcher(lines[i]);
                if (m.find()) {
                    Map<String, Object> violation = buildViolation(rule.action, rule.toolName, rule.reason, i + 1);
                    if (writeAudit) {
                        recordViolation(violation, userId, codeHash);
                    }
                    violations.add(violation);
                }
            }
        }
        return violations;
    }

    /**
     * 判断模块是否在白名单(含 os.path 等子模块前缀放行)
     */
    private boolean isAllowedModule(String module) {
        if (ALLOWED_IMPORTS.contains(module)) {
            return true;
        }
        // os.path 类子模块前缀放行
        for (String prefix : ALLOWED_IMPORT_PREFIXES) {
            if (module.startsWith(prefix + ".")) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据模块名推断 import 违规的动作类型
     */
    private String resolveImportAction(String module) {
        if (module.startsWith("os") && !module.startsWith("os.path")) {
            return "process_spawn"; // os 主模块: 进程/系统操作风险
        }
        if (module.equals("socket") || module.equals("urllib") || module.equals("requests")
                || module.equals("http") || module.equals("ftplib")) {
            return "network_read";
        }
        if (module.equals("shutil") || module.equals("pickle") || module.equals("ctypes")) {
            return "file_write";
        }
        return "import_exec";
    }

    /**
     * 构造违规明细 Map
     */
    private Map<String, Object> buildViolation(String action, String toolName, String reason, int lineNo) {
        Map<String, Object> violation = new LinkedHashMap<>();
        violation.put("action", action);
        violation.put("toolName", toolName);
        violation.put("reason", reason);
        violation.put("lineHint", lineNo);
        return violation;
    }

    /**
     * 写入拦截审计表(intercepted=1)
     */
    private void recordViolation(Map<String, Object> violation, Integer userId, String codeHash) {
        ToolInterceptLog entry = new ToolInterceptLog();
        entry.setUserId(userId);
        entry.setToolName((String) violation.get("toolName"));
        entry.setAction((String) violation.get("action"));
        entry.setIntercepted(1);
        entry.setReason(truncate((String) violation.get("reason"), 200));
        entry.setCodeHash(codeHash);
        interceptLogMapper.insert(entry);
    }

    /**
     * 日志实体转 Map(统计接口用)
     */
    private Map<String, Object> logToMap(ToolInterceptLog entry) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("logId", entry.getLogId());
        map.put("userId", entry.getUserId());
        map.put("toolName", entry.getToolName());
        map.put("action", entry.getAction());
        map.put("intercepted", entry.getIntercepted());
        map.put("reason", entry.getReason());
        map.put("createdAt", entry.getCreatedAt() == null ? null : entry.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return map;
    }

    /**
     * 截断字符串到指定长度(防止超出字段长度)
     */
    private String truncate(String text, int maxLen) {
        if (text == null) {
            return null;
        }
        return text.length() <= maxLen ? text : text.substring(0, maxLen);
    }

    /**
     * 计算字符串的 SHA-256 十六进制摘要(代码审计哈希)
     */
    private String sha256Hex(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            log.error("ToolWhitelistService.sha256Hex 执行出错: " + e.getMessage(), e);
            return String.valueOf(text.hashCode());
        }
    }
}
