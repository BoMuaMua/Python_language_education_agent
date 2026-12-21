package com.python_language_education_agent.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private Integer userId;
    private String phone;
    private String name;
    private Integer age;
    private Integer gender;
    private String email;
    private Integer role;
    private String password;
    private LocalDateTime createTime;
}