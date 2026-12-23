package com.python_language_education_agent.auth.config;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * <p>
 * 注册认证拦截器
 */
@Configuration
@Slf4j
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("WebMvcConfig.addInterceptors 事件流: 进入, registry=" + registry);
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")  // 拦截所有 /api/** 请求
                .excludePathPatterns(        // 排除以下路径
                        "/api/auth/login",   // 登录接口
                        "/api/auth/register", // 注册接口
                        "/api/auth/status",  // 状态查询接口
                        "/api/auth/logout",  // 登出接口（Token 已在请求体中，无需拦截）
                        "/api/courses"       // 课程列表（公开读取，无需登录）
                );
    }
}
