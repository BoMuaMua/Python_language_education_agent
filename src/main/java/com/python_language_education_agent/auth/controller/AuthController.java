package com.python_language_education_agent.auth.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.auth.entity.vo.RegisterVo;
import com.python_language_education_agent.auth.entity.vo.LoginVo;
import com.python_language_education_agent.auth.entity.vo.ChangePasswordVo;
import com.python_language_education_agent.auth.service.AuthService;
import com.python_language_education_agent.auth.jwt.JwtUtil;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.auth.config.JwtProperties;
import com.python_language_education_agent.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 (统一返回 Result<T>)
 */
@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;

    public AuthController(AuthService authService, JwtUtil jwtUtil, JwtProperties jwtProperties) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
        this.jwtProperties = jwtProperties;
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterVo vo) {
        log.info("AuthController.register 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        // 注册用户固定为学生角色(role=1),不接受外部传入角色
        User user = authService.register(vo.getPhone(), vo.getPassword(), vo.getName(), vo.getAge(), vo.getGender(), vo.getEmail(), 1);

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("phone", user.getPhone());
        data.put("name", user.getName());
        data.put("role", user.getRole());

        result = Result.success("注册成功", data);
        log.info("AuthController.register 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginVo vo) {
        log.info("AuthController.login 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        User user = authService.login(vo.getPhone(), vo.getPassword());

        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getUserId(), user.getPhone(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("phone", user.getPhone());
        data.put("name", user.getName());
        data.put("role", user.getRole());
        data.put("token", token);

        result = Result.success("登录成功", data);
        log.info("AuthController.login 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 登出（Token 加入黑名单）
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        log.info("AuthController.logout 事件流: 进入, request=" + request);
        Result<Void> result; // 事件流日志临时变量
        String token = extractToken(request);
        if (token != null && !token.isEmpty()) {
            jwtUtil.invalidateToken(token);
        }
        result = Result.success("登出成功", null);
        log.info("AuthController.logout 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 修改密码（需验证旧密码）
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody ChangePasswordVo vo) {
        log.info("AuthController.changePassword 事件流: 进入, vo=" + vo);
        Result<Void> result; // 事件流日志临时变量
        UserContext.CurrentUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(401, "未认证");
        }

        authService.changePassword(currentUser.getUserId(), vo.getOldPassword(), vo.getNewPassword());
        result = Result.success("密码修改成功", null);
        log.info("AuthController.changePassword 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 当前登录用户信息
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        log.info("AuthController.me 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        UserContext.CurrentUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(401, "未认证");
        }

        User user = authService.getUserById(currentUser.getUserId());

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("phone", user.getPhone());
        data.put("name", user.getName());
        data.put("age", user.getAge());
        data.put("gender", user.getGender());
        data.put("email", user.getEmail());
        data.put("role", user.getRole());

        result = Result.success(data);
        log.info("AuthController.me 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 鉴权状态
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        log.info("AuthController.status 事件流: 进入");
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Map<String, Object> data = new HashMap<>();
        data.put("authEnabled", authService.isAuthEnabled());
        result = Result.success(data);
        log.info("AuthController.status 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 从请求头中提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        log.info("AuthController.extractToken 事件流: 进入, request=" + request);
        String result; // 事件流日志临时变量
        String header = request.getHeader(jwtProperties.getHeader());
        if (header != null && header.startsWith(jwtProperties.getPrefix())) {
            result = header.substring(jwtProperties.getPrefix().length());
            log.info("AuthController.extractToken 事件流: 返回, 结果: " + result);
            return result;
        }
        result = null;
        log.info("AuthController.extractToken 事件流: 返回, 结果: " + result);
        return result;
    }
}