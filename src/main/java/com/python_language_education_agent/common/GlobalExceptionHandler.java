package com.python_language_education_agent.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器: 把异常统一转成 Result 错误响应
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 业务异常: 按业务码返回 (如 400 手机号已注册)
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        log.info("GlobalExceptionHandler.handleBusiness 事件流: 进入, e=[异常]");
        log.error("GlobalExceptionHandler.handleBusiness 报错内容: " + e.getMessage(), e);
        ResponseEntity<Result<Void>> result; // 事件流日志临时变量
        Result<Void> body = Result.error(e.getCode(), e.getMessage());
        result = ResponseEntity.status(e.getCode()).body(body);
        log.info("GlobalExceptionHandler.handleBusiness 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        log.info("GlobalExceptionHandler.handleIllegalArgument 事件流: 进入, e=[异常]");
        log.error("GlobalExceptionHandler.handleIllegalArgument 报错内容: " + e.getMessage(), e);
        ResponseEntity<Result<Void>> result; // 事件流日志临时变量
        Result<Void> body = Result.error(400, "参数错误: " + e.getMessage());
        result = ResponseEntity.status(400).body(body);
        log.info("GlobalExceptionHandler.handleIllegalArgument 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 其他未捕获异常: 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleOther(Exception e) {
        log.info("GlobalExceptionHandler.handleOther 事件流: 进入, e=[异常]");
        log.error("GlobalExceptionHandler.handleOther 报错内容: " + e.getMessage(), e);
        ResponseEntity<Result<Void>> result; // 事件流日志临时变量
        Result<Void> body = Result.error(500, "服务器内部错误: " + e.getMessage());
        result = ResponseEntity.status(500).body(body);
        log.info("GlobalExceptionHandler.handleOther 事件流: 返回, 结果: " + result);
        return result;
    }
}