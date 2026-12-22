package com.python_language_education_agent.auth.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 认证服务
 */
@Service
@Slf4j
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
        log.info("AuthService.register 事件流: 进入, phone=" + phone + ", password=[已脱敏], name=" + name + ", age=" + age + ", gender=" + gender + ", email=" + email + ", role=" + role);
        User result; // 事件流日志临时变量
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
        result = userMapper.findByPhone(phone);
        log.info("AuthService.register 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 登录
     */
    public User login(String phone, String password) {
        log.info("AuthService.login 事件流: 进入, phone=" + phone + ", password=[已脱敏]");
        User result; // 事件流日志临时变量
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
        result = user;
        log.info("AuthService.login 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 修改密码（需验证旧密码）
     *
     * @param userId      用户 ID（从 Token 上下文获取）
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        log.info("AuthService.changePassword 事件流: 进入, userId=" + userId + ", oldPassword=[已脱敏], newPassword=[已脱敏]");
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
        log.info("AuthService.getUserById 事件流: 进入, userId=" + userId);
        User result; // 事件流日志临时变量
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        result = user;
        log.info("AuthService.getUserById 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 密码哈希 (SHA-256)
     */
    private String hashPassword(String password) {
        log.info("AuthService.hashPassword 事件流: 进入, password=[已脱敏]");
        String result; // 事件流日志临时变量
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            result = hexString.toString();
            log.info("AuthService.hashPassword 事件流: 返回, 结果: " + result);
            return result;
        } catch (NoSuchAlgorithmException e) {
            log.error("AuthService.hashPassword 执行出错: " + e.getMessage(), e);
            throw new BusinessException(500, "密码哈希失败");
        }
    }

    public boolean isAuthEnabled() {
        return authEnabled;
    }
}
