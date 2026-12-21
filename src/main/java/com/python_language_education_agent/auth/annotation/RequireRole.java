package com.python_language_education_agent.auth.annotation;

import java.lang.annotation.*;

/**
 * 角色权限注解
 * <p>
 * 标注在 Controller 方法或类上，表示需要指定角色才能访问。
 * 可标注多个角色，满足任一角色即可访问。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /**
     * 允许的角色列表
     * 1: 学生, 2: 教师, 3: 超级管理员
     */
    int[] value();
}
