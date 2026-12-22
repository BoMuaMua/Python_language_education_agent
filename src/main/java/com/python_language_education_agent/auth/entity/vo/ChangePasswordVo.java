package com.python_language_education_agent.auth.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 修改密码请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordVo {
    /** 旧密码 */
    private String oldPassword;

    /** 新密码 */
    private String newPassword;
}