package com.python_language_education_agent.common;

import lombok.extern.slf4j.Slf4j;


/**
 * 统一响应体 (正确响应 + 错误响应)
 *
 * code: 业务状态码 (200=成功, 400=参数/业务错误, 401=未认证, 403=无权限, 500=服务器错误)
 * message: 提示信息
 * data: 业务数据 (可为 null)
 * timestamp: 服务器时间戳 (毫秒)
 */
@Slf4j
public class Result<T> {

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // ===== 成功响应 =====

    public static <T> Result<T> success() {
        log.info("Result.success 事件流: 进入");
        Result<T> result; // 事件流日志临时变量
        result = new Result<>(200, "操作成功", null);
        log.info("Result.success 事件流: 返回, 结果: " + result);
        return result;
    }

    public static <T> Result<T> success(T data) {
        log.info("Result.success 事件流: 进入, data=" + data);
        Result<T> result; // 事件流日志临时变量
        result = new Result<>(200, "操作成功", data);
        log.info("Result.success 事件流: 返回, 结果: " + result);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        log.info("Result.success 事件流: 进入, message=" + message + ", data=" + data);
        Result<T> result; // 事件流日志临时变量
        result = new Result<>(200, message, data);
        log.info("Result.success 事件流: 返回, 结果: " + result);
        return result;
    }

    // ===== 错误响应 =====

    public static <T> Result<T> error(String message) {
        log.info("Result.error 事件流: 进入, message=" + message);
        Result<T> result; // 事件流日志临时变量
        result = new Result<>(400, message, null);
        log.info("Result.error 事件流: 返回, 结果: " + result);
        return result;
    }

    public static <T> Result<T> error(int code, String message) {
        log.info("Result.error 事件流: 进入, code=[已脱敏], message=" + message);
        Result<T> result; // 事件流日志临时变量
        result = new Result<>(code, message, null);
        log.info("Result.error 事件流: 返回, 结果: " + result);
        return result;
    }

    public static <T> Result<T> error(int code, String message, T data) {
        log.info("Result.error 事件流: 进入, code=[已脱敏], message=" + message + ", data=" + data);
        Result<T> result; // 事件流日志临时变量
        result = new Result<>(code, message, data);
        log.info("Result.error 事件流: 返回, 结果: " + result);
        return result;
    }

    // ===== getter/setter =====

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}