package com.python_language_education_agent.common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器: 把异常统一转成 Result 错误响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常: 按业务码返回 (如 400 手机号已注册)
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        Result<Void> body = Result.error(e.getCode(), e.getMessage());
        return ResponseEntity.status(e.getCode()).body(body);
    }

    /**
     * 非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        Result<Void> body = Result.error(400, "参数错误: " + e.getMessage());
        return ResponseEntity.status(400).body(body);
    }

    /**
     * 其他未捕获异常: 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleOther(Exception e) {
        Result<Void> body = Result.error(500, "服务器内部错误: " + e.getMessage());
        return ResponseEntity.status(500).body(body);
    }
}