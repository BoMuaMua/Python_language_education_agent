package com.python_language_education_agent.entity;

import gaarason.database.annotation.Primary;
import gaarason.database.annotation.Table;

import java.time.LocalDateTime;

@Table(name = "users")
public class User {

    @Primary
    private Integer userId;

    private String phone;

    private String name;

    private Integer age;

    private Integer gender;

    private String email;

    private Integer role;

    private String password;

    private LocalDateTime createTime;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
