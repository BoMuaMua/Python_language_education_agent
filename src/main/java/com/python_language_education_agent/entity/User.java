package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private Integer userId;  // 用户ID
    private Integer phone;  // 用户手机号
    private String name;    // 用户姓名
    private Integer age;    // 用户年龄
    private Integer gender;  // 性别(0:未知,1:男,2:女)
    private String email;   // 邮箱
    private Integer role;   // 用户角色(1:学生,2:教师,3:超级管理员)
    private String password;    // 用户密码
    private LocalDateTime createTime;  // 创建时间(用户管理审计用)
}
