package com.python_language_education_agent.user.service;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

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

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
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
     * 转换为 Map（隐藏密码）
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
        map.put("role", user.getRole());
        map.put("createTime", user.getCreateTime());
        result = map;
        log.info("UserService.toMap 事件流: 返回, 结果: " + result);
        return result;
    }
}
