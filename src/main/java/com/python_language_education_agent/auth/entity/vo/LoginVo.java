package com.python_language_education_agent.auth.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 登录请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVo {
    /** 手机号 */
    private String phone;

    /** 密码 */
    private String password;
}