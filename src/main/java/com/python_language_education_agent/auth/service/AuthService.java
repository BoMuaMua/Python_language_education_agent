package com.python_language_education_agent.auth.service;

import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.entity.User;
import com.python_language_education_agent.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 认证服务
 */
@Service
public class AuthService {

    private final UserMapper userMapper;

    @Value("${auth.enabled:true}")
    private boolean authEnabled;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 注册
     */
    public User register(String phone, String password, String name, Integer age, Integer gender, String email, Integer role) {
        if (phone == null || phone.isBlank()) {
            throw new BusinessException("手机号不能为空");
        }
        if (password == null || password.isBlank()) {
            throw new BusinessException("密码不能为空");
        }
        if (userMapper.existsByPhone(phone)) {
            throw new BusinessException("手机号已注册");
        }
        if (email != null && !email.isBlank() && userMapper.existsByEmail(email)) {
            throw new BusinessException("邮箱已注册");
        }

        User user = new User();
        user.setPhone(phone);
        user.setPassword(hashPassword(password));
        user.setName(name);
        user.setAge(age);
        user.setGender(gender);
        user.setEmail(email);
        user.setRole(role != null ? role : 1);

        userMapper.insert(user);
        return userMapper.findByPhone(phone);
    }

    /**
     * 登录
     */
    public User login(String phone, String password) {
        if (phone == null || phone.isBlank()) {
            throw new BusinessException("手机号不能为空");
        }
        if (password == null || password.isBlank()) {
            throw new BusinessException("密码不能为空");
        }
        User user = userMapper.findByPhone(phone);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (!user.getPassword().equals(hashPassword(password))) {
            throw new BusinessException(401, "密码错误");
        }
        return user;
    }

    /**
     * 修改密码（需验证旧密码）
     *
     * @param userId      用户 ID（从 Token 上下文获取）
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        if (oldPassword == null || oldPassword.isBlank()) {
            throw new BusinessException("旧密码不能为空");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new BusinessException("新密码不能为空");
        }
        if (newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能少于 6 位");
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (!user.getPassword().equals(hashPassword(oldPassword))) {
            throw new BusinessException(401, "旧密码错误");
        }

        user.setPassword(hashPassword(newPassword));
        userMapper.update(user);
    }

    /**
     * 获取用户信息（按 ID）
     */
    public User getUserById(Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return user;
    }

    /**
     * 密码哈希 (SHA-256)
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(500, "密码哈希失败");
        }
    }

    public boolean isAuthEnabled() {
        return authEnabled;
    }
}
