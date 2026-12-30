package com.python_language_education_agent.user.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 创建用户请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateVo {
    /** 手机号（登录账号，唯一） */
    private String phone;

    /** 密码（明文传入，服务端 SHA-256 哈希存储） */
    private String password;

    /** 姓名 */
    private String name;

    /** 年龄 */
    private Integer age;

    /** 性别：1男 2女 */
    private Integer gender;

    /** 邮箱 */
    private String email;

    /** 归属班级 ID（可空） */
    private Integer classId;

    /** 角色：1学生 2教师 3超管（默认1） */
    private Integer role;
}
