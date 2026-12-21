package com.python_language_education_agent.auth.controller;

import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.entity.User;
import com.python_language_education_agent.auth.service.AuthService;
import com.python_language_education_agent.auth.jwt.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 (统一返回 Result<T>)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, Object> request) {
        String phone = (String) request.get("phone");
        String password = (String) request.get("password");
        String name = (String) request.get("name");
        Integer age = request.get("age") != null ? Integer.valueOf(request.get("age").toString()) : null;
        Integer gender = request.get("gender") != null ? Integer.valueOf(request.get("gender").toString()) : null;
        String email = (String) request.get("email");
        Integer role = request.get("role") != null ? Integer.valueOf(request.get("role").toString()) : null;

        User user = authService.register(phone, password, name, age, gender, email, role);

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("phone", user.getPhone());
        data.put("name", user.getName());
        data.put("role", user.getRole());

        return Result.success("注册成功", data);
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String phone = request.get("phone");
        String password = request.get("password");

        User user = authService.login(phone, password);

        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getUserId(), user.getPhone(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("phone", user.getPhone());
        data.put("name", user.getName());
        data.put("role", user.getRole());
        data.put("token", token);

        return Result.success("登录成功", data);
    }

    /**
     * 鉴权状态
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Map<String, Object> data = new HashMap<>();
        data.put("authEnabled", authService.isAuthEnabled());
        return Result.success(data);
    }
}