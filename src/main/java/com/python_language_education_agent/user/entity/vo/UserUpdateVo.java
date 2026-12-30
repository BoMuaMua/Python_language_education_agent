package com.python_language_education_agent.user.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 更新用户请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateVo {
    /** 姓名 */
    private String name;

    /** 年龄 */
    private Integer age;

    /** 性别：1男 2女 */
    private Integer gender;

    /** 邮箱 */
    private String email;

    /** 新密码（明文传入，为空则不改密码） */
    private String password;

    /** 归属班级 ID（为空则不改；传 0 表示移除班级归属） */
    private Integer classId;
}
