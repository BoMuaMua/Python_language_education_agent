package com.python_language_education_agent.auth.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 注册请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterVo {
    /** 手机号 */
    private String phone;

    /** 密码 */
    private String password;

    /** 姓名 */
    private String name;

    /** 年龄 */
    private Integer age;

    /** 性别 */
    private Integer gender;

    /** 邮箱 */
    private String email;

    /** 角色 */
    private Integer role;
}
