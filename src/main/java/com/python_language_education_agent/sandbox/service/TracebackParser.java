package com.python_language_education_agent.sandbox.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Traceback 结构化解析器：解析 Python traceback 文本，
 * 提取 errorType / lineNumber / message / syntaxUnit / suggestion（中文修复建议）。
 * <p>
 * 解析过程不抛异常：任何解析失败都返回 errorType="Unknown" 的结构化结果。
 */
@Service
@Slf4j
public class TracebackParser {

    /** 事件流日志临时变量: 从 'File "xxx", line N' 提取行号的正则(兼容 <string> 与临时文件名) */
    private static final Pattern LINE_NO_PATTERN = Pattern.compile("File \"[^\"]+\", line (\\d+)");

    /** 事件流日志临时变量: 匹配最终错误行 "ErrorType: message" 的正则 */
    private static final Pattern ERROR_LINE_PATTERN = Pattern.compile("(\\w*(?:Error|Exception)):\\s*(.*)");

    /** 事件流日志临时变量: 从错误消息中提取错误名称(如 'foo')的正则 */
    private static final Pattern NAME_IN_MSG_PATTERN = Pattern.compile("'([^']+)'");

    /**
     * 解析 Python traceback 文本
     *
     * @param stderr Python 执行的 stderr 文本
     * @return 结构化结果 Map：errorType/lineNumber/message/syntaxUnit/suggestion
     */
    public Map<String, Object> parse(String stderr) {
        log.info("TracebackParser.parse 事件流: 进入, stderr=" + stderr);
        Map<String, Object> result = new HashMap<>(); // 事件流日志临时变量
        try {
            if (stderr == null || stderr.isBlank()) {
                result.put("errorType", "Unknown");
                result.put("lineNumber", null);
                result.put("message", null);
                result.put("syntaxUnit", null);
                result.put("suggestion", "未能解析出错误信息, 请检查代码后重试");
                log.info("TracebackParser.parse 事件流: 返回, 结果: " + result);
                return result;
            }

            String errorType = null; // 事件流日志临时变量
            String message = null; // 事件流日志临时变量
            // 逐行扫描, 取最后一个 "XxxError: message" 行作为错误类型与错误消息
            String[] lines = stderr.split("\\R");
            for (String line : lines) {
                Matcher m = ERROR_LINE_PATTERN.matcher(line.trim());
                if (m.matches()) {
                    errorType = m.group(1);
                    message = m.group(2);
                }
            }

            Integer lineNumber = null; // 事件流日志临时变量
            // 从 'File "<string>", line N' 提取行号(取最后一个帧 = 报错位置)
            Matcher lineMatcher = LINE_NO_PATTERN.matcher(stderr);
            while (lineMatcher.find()) {
                lineNumber = Integer.parseInt(lineMatcher.group(1));
            }

            Integer syntaxUnit = mapSyntaxUnit(errorType, message, stderr);
            String suggestion = buildSuggestion(errorType, syntaxUnit);

            result.put("errorType", errorType == null ? "Unknown" : errorType);
            result.put("lineNumber", lineNumber);
            result.put("message", message);
            result.put("syntaxUnit", syntaxUnit);
            result.put("suggestion", suggestion);
        } catch (Exception e) {
            log.error("TracebackParser.parse 执行出错: " + e.getMessage(), e);
            // 解析失败返回 errorType="Unknown" 的结构化结果, 不抛异常
            result = new HashMap<>();
            result.put("errorType", "Unknown");
            result.put("lineNumber", null);
            result.put("message", null);
            result.put("syntaxUnit", null);
            result.put("suggestion", "未能解析出错误信息, 请检查代码后重试");
        }
        log.info("TracebackParser.parse 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 错误类型 → 语法单元(1-8) 映射, 映射失败返回 null
     * NameError→1(消息含函数名则→6); IndentationError→3; TypeError→2; ZeroDivisionError→2;
     * IndexError→7; KeyError→7; AttributeError→8; SyntaxError(含'invalid syntax'→3, 其他→1)
     */
    private Integer mapSyntaxUnit(String errorType, String message, String stderr) {
        Integer syntaxUnit; // 事件流日志临时变量
        if (errorType == null) {
            syntaxUnit = null;
        } else {
            switch (errorType) {
                case "NameError" -> {
                    // 若消息指向的名称在代码中以 'name(' 形式出现(函数调用), 则映射到函数与方法
                    String name = null; // 事件流日志临时变量
                    if (message != null) {
                        Matcher m = NAME_IN_MSG_PATTERN.matcher(message);
                        if (m.find()) {
                            name = m.group(1);
                        }
                    }
                    boolean functionCall = name != null && stderr.contains(name + "(");
                    syntaxUnit = functionCall ? 6 : 1;
                }
                case "IndentationError" -> syntaxUnit = 3;
                case "TypeError" -> syntaxUnit = 2;
                case "ZeroDivisionError" -> syntaxUnit = 2;
                case "IndexError" -> syntaxUnit = 7;
                case "KeyError" -> syntaxUnit = 7;
                case "AttributeError" -> syntaxUnit = 8;
                case "SyntaxError" -> syntaxUnit = (message != null && message.contains("invalid syntax")) ? 3 : 1;
                default -> syntaxUnit = null;
            }
        }
        return syntaxUnit;
    }

    /**
     * 按错误类型生成中文修复建议
     */
    private String buildSuggestion(String errorType, Integer syntaxUnit) {
        String suggestion; // 事件流日志临时变量
        if (errorType == null) {
            suggestion = "未能识别错误类型, 请检查代码语法与运行环境";
        } else {
            switch (errorType) {
                case "NameError" -> suggestion = (syntaxUnit != null && syntaxUnit == 6)
                        ? "函数未定义或未导入, 请检查函数名拼写, 并确认在使用前已定义(语法单元: 函数与方法)"
                        : "变量未定义, 请检查变量名拼写, 并确认使用前已赋值(语法单元: 变量与类型)";
                case "IndentationError" -> suggestion = "缩进错误, 请检查条件分支与代码块的缩进是否对齐(建议每级4个空格)(语法单元: 条件分支)";
                case "TypeError" -> suggestion = "类型错误, 请检查运算对象类型是否正确, 是否需要类型转换(语法单元: 运算与转换)";
                case "ZeroDivisionError" -> suggestion = "除数为零, 请检查除数是否可能为0, 增加除零判断(语法单元: 运算与转换)";
                case "IndexError" -> suggestion = "索引越界, 请检查列表索引是否在有效范围内(语法单元: 列表与字典)";
                case "KeyError" -> suggestion = "字典键不存在, 请检查键名拼写, 或使用 get() 提供默认值(语法单元: 列表与字典)";
                case "AttributeError" -> suggestion = "对象没有对应属性或方法, 请检查字符串处理方法是否使用正确(语法单元: 字符串处理)";
                case "SyntaxError" -> suggestion = "语法错误, 请检查关键字拼写、冒号、括号与引号是否配对(语法单元: "
                        + ((syntaxUnit != null && syntaxUnit == 3) ? "条件分支" : "变量与类型") + ")";
                default -> suggestion = "未知错误, 请结合错误消息检查代码";
            }
        }
        return suggestion;
    }
}
