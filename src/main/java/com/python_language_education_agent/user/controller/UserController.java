package com.python_language_education_agent.user.controller;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.auth.annotation.RequireRole;
import com.python_language_education_agent.user.entity.User;
import com.python_language_education_agent.user.entity.vo.UpdateRoleVo;
import com.python_language_education_agent.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理控制器（超管控制台，仅角色3可访问）
 */
@RestController
@RequestMapping("/api/users")
@RequireRole({3})
@Slf4j
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    /**
     * 用户列表（可选 role 参数过滤）
     */
    @GetMapping
    public Result<List<Map<String, Object>>> listUsers(@RequestParam(required = false) Integer role) {
        log.info("UserController.listUsers 事件流: 进入, role=" + role);
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量
        List<User> users = service.listUsers(role);
        result = Result.success(users.stream().map(this::toMap).collect(Collectors.toList()));
        log.info("UserController.listUsers 事件流: 返回, 结果: " + users.size() + "条");
        return result;
    }

    /**
     * 修改用户角色
     */
    @PutMapping("/{userId}/role")
    public Result<Map<String, Object>> updateUserRole(@PathVariable Integer userId, @RequestBody UpdateRoleVo vo) {
        log.info("UserController.updateUserRole 事件流: 进入, userId=" + userId + ", vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量
        Map<String, Object> data = service.updateUserRole(userId, vo.getRole());
        result = Result.success("角色修改成功", data);
        log.info("UserController.updateUserRole 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public Result<Void> deleteUser(@PathVariable Integer userId) {
        log.info("UserController.deleteUser 事件流: 进入, userId=" + userId);
        Result<Void> result; // 事件流日志临时变量
        service.deleteUser(userId);
        result = Result.success("用户已删除", null);
        log.info("UserController.deleteUser 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 转换为 Map（隐藏密码）
     */
    private Map<String, Object> toMap(User user) {
        log.info("UserController.toMap 事件流: 进入");
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("userId", user.getUserId());
        map.put("phone", user.getPhone());
        map.put("name", user.getName());
        map.put("age", user.getAge());
        map.put("gender", user.getGender());
        map.put("email", user.getEmail());
        map.put("role", user.getRole());
        map.put("createTime", user.getCreateTime());
        result = map;
        log.info("UserController.toMap 事件流: 返回, 结果: " + result);
        return result;
    }
}
