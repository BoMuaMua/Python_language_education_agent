package com.python_language_education_agent.auth.controller;

import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.context.UserContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器（用于验证 JWT 认证和角色权限）
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    @Value("${auth.enabled:true}")
    private boolean authEnabled;

    /**
     * 获取当前用户信息（需要认证）
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        Map<String, Object> data = new HashMap<>();

        if (!authEnabled) {
            // auth 关闭时返回匿名信息
            data.put("anonymous", true);
            data.put("message", "认证已关闭，无需 Token");
            return Result.success(data);
        }

        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            return Result.error(401, "未认证");
        }

        data.put("userId", user.getUserId());
        data.put("phone", user.getPhone());
        data.put("role", user.getRole());
        return Result.success(data);
    }

    /**
     * 教师专用接口（需要角色 2 或 3）
     */
    @GetMapping("/teacher-only")
    @RequireRole({2, 3})
    public Result<String> teacherOnly() {
        return Result.success("教师专属内容");
    }

    /**
     * 管理员专用接口（需要角色 3）
     */
    @GetMapping("/admin-only")
    @RequireRole({3})
    public Result<String> adminOnly() {
        return Result.success("管理员专属内容");
    }
}
