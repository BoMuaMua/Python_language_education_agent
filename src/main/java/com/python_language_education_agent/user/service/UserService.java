package com.python_language_education_agent.user.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.user.mapper.ClassesMapper;
import com.python_language_education_agent.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理服务（超管控制台）
 */
@Service
@Slf4j
public class UserService {

    private final UserMapper userMapper;
    private final ClassesMapper classesMapper;

    public UserService(UserMapper userMapper, ClassesMapper classesMapper) {
        this.userMapper = userMapper;
        this.classesMapper = classesMapper;
    }

    /**
     * 用户列表（可选按角色过滤）
     */
    public List<User> listUsers(Integer role) {
        log.info("UserService.listUsers 事件流: 进入, role=" + role);
        List<User> result; // 事件流日志临时变量
        if (role != null) {
            result = userMapper.findByRole(role);
        } else {
            result = userMapper.findAll();
        }
        log.info("UserService.listUsers 事件流: 返回, 结果: " + result.size() + "条");
        return result;
    }

    /**
     * 用户详情
     */
    public Map<String, Object> getUserDetail(Integer userId) {
        log.info("UserService.getUserDetail 事件流: 进入, userId=" + userId);
        Map<String, Object> result; // 事件流日志临时变量
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        result = toMap(user);
        log.info("UserService.getUserDetail 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 创建用户（超管控制台）
     */
    public Map<String, Object> createUser(String phone, String password, String name, Integer age, Integer gender,
                                          String email, Integer classId, Integer role) {
        log.info("UserService.createUser 事件流: 进入, phone=" + phone + ", password=[已脱敏], name=" + name + ", role=" + role);
        Map<String, Object> result; // 事件流日志临时变量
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
        if (role != null && (role < 1 || role > 3)) {
            throw new BusinessException("角色必须在 1-3 之间（1学生 2教师 3超管）");
        }
        if (classId != null && classId != 0 && classesMapper.findByClassId(classId) == null) {
            throw new BusinessException(404, "班级不存在");
        }

        User user = new User();
        user.setPhone(phone);
        user.setPassword(hashPassword(password));
        user.setName(name);
        user.setAge(age);
        user.setGender(gender);
        user.setEmail(email);
        user.setRole(role != null ? role : 1);
        if (classId != null && classId != 0) {
            user.setClassId(classId);
        }
        userMapper.insert(user);
        result = toMap(userMapper.findByPhone(phone));
        log.info("UserService.createUser 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 更新用户（姓名/年龄/性别/邮箱/密码/班级归属）
     */
    public Map<String, Object> updateUser(Integer userId, String name, Integer age, Integer gender,
                                          String email, String password, Integer classId) {
        log.info("UserService.updateUser 事件流: 进入, userId=" + userId + ", password=[已脱敏], classId=" + classId);
        Map<String, Object> result; // 事件流日志临时变量
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (email != null && !email.isBlank() && !email.equals(user.getEmail()) && userMapper.existsByEmail(email)) {
            throw new BusinessException("邮箱已注册");
        }
        if (classId != null && classId != 0 && classesMapper.findByClassId(classId) == null) {
            throw new BusinessException(404, "班级不存在");
        }

        if (name != null) {
            user.setName(name);
        }
        if (age != null) {
            user.setAge(age);
        }
        if (gender != null) {
            user.setGender(gender);
        }
        if (email != null) {
            user.setEmail(email);
        }
        if (password != null && !password.isBlank()) {
            user.setPassword(hashPassword(password));
        }
        if (classId != null) {
            user.setClassId(classId == 0 ? null : classId);
        }
        userMapper.update(user);
        result = toMap(userMapper.findById(userId));
        log.info("UserService.updateUser 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 修改用户角色
     */
    public Map<String, Object> updateUserRole(Integer userId, Integer role) {
        log.info("UserService.updateUserRole 事件流: 进入, userId=" + userId + ", role=" + role);
        Map<String, Object> result; // 事件流日志临时变量
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        if (role == null || role < 1 || role > 3) {
            throw new BusinessException("角色必须在 1-3 之间（1学生 2教师 3超管）");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        userMapper.updateRole(userId, role);
        result = toMap(userMapper.findById(userId));
        log.info("UserService.updateUserRole 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除用户
     */
    public void deleteUser(Integer userId) {
        log.info("UserService.deleteUser 事件流: 进入, userId=" + userId);
        if (userId == null) {
            throw new BusinessException("用户 ID 不能为空");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        userMapper.deleteById(userId);
        log.info("UserService.deleteUser 事件流: 返回, 结果: 已删除");
    }

    /**
     * 密码哈希 (SHA-256，与 AuthService 保持一致)
     */
    private String hashPassword(String password) {
        log.info("UserService.hashPassword 事件流: 进入, password=[已脱敏]");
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
            log.info("UserService.hashPassword 事件流: 返回, 结果: " + result);
            return result;
        } catch (NoSuchAlgorithmException e) {
            log.error("UserService.hashPassword 执行出错: " + e.getMessage(), e);
            throw new BusinessException(500, "密码哈希失败");
        }
    }

    /**
     * 转换为 Map（隐藏密码，附带班级归属）
     */
    private Map<String, Object> toMap(User user) {
        log.info("UserService.toMap 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new HashMap<>();
        map.put("userId", user.getUserId());
        map.put("phone", user.getPhone());
        map.put("name", user.getName());
        map.put("age", user.getAge());
        map.put("gender", user.getGender());
        map.put("email", user.getEmail());
        map.put("classId", user.getClassId());
        map.put("role", user.getRole());
        map.put("createTime", user.getCreateTime());
        result = map;
        log.info("UserService.toMap 事件流: 返回, 结果: " + result);
        return result;
    }
}
