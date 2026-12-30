package com.python_language_education_agent.user.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Primary
    private Integer userId;

    private String phone;

    private String name;

    private Integer age;

    private Integer gender;

    private String email;

    /** 归属班级 ID（可空） */
    private Integer classId;

    private Integer role;

    private String password;

    private LocalDateTime createTime;
}
