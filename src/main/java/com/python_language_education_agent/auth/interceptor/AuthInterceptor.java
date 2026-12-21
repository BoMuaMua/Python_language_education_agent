package com.python_language_education_agent.auth.interceptor;

import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.auth.config.JwtProperties;
import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.auth.jwt.JwtUtil;
import com.python_language_education_agent.common.BusinessException;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 认证拦截器
 * <p>
 * 1. 校验 JWT Token（受 auth.enabled 开关控制）
 * 2. 注入当前用户上下文
 * 3. 校验角色权限（受 role.permission.enabled 开关控制）
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;

    @Value("${auth.enabled:true}")
    private boolean authEnabled;

    @Value("${role.permission.enabled:true}")
    private boolean rolePermissionEnabled;

    public AuthInterceptor(JwtUtil jwtUtil, JwtProperties jwtProperties) {
        this.jwtUtil = jwtUtil;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 非 Controller 方法直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 如果认证未启用，直接放行
        if (!authEnabled) {
            return true;
        }

        // 1. 提取 Token
        String token = extractToken(request);
        if (token == null || token.isEmpty()) {
            throw new BusinessException(401, "未提供认证 Token");
        }

        // 2. 验证 Token
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "Token 无效或已过期");
        }

        // 3. 解析 Token 并注入上下文
        Claims claims = jwtUtil.parseToken(token);
        Integer userId = claims.get("userId", Integer.class);
        String phone = claims.get("phone", String.class);
        Integer role = claims.get("role", Integer.class);

        UserContext.setCurrentUser(new UserContext.CurrentUser(userId, phone, role));

        // 4. 角色权限校验（如果启用）
        if (rolePermissionEnabled) {
            checkRolePermission(handlerMethod, role);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束后清除上下文
        UserContext.clear();
    }

    /**
     * 从请求头中提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(jwtProperties.getHeader());
        if (header != null && header.startsWith(jwtProperties.getPrefix())) {
            return header.substring(jwtProperties.getPrefix().length());
        }
        return null;
    }

    /**
     * 校验角色权限
     */
    private void checkRolePermission(HandlerMethod handlerMethod, Integer userRole) {
        // 先检查方法上的注解
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);

        // 再检查类上的注解
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 没有注解则放行
        if (requireRole == null) {
            return;
        }

        // 检查用户角色是否在允许列表中
        int[] allowedRoles = requireRole.value();
        for (int allowedRole : allowedRoles) {
            if (allowedRole == userRole) {
                return;
            }
        }

        // 角色不匹配，抛出 403
        throw new BusinessException(403, "无权限访问此资源");
    }
}
