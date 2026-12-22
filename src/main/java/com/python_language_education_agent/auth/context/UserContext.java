package com.python_language_education_agent.auth.context;

import lombok.extern.slf4j.Slf4j;


/**
 * 当前用户上下文（ThreadLocal）
 */
@Slf4j
public class UserContext {

    private static final ThreadLocal<CurrentUser> CURRENT_USER = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(CurrentUser user) {
        log.info("UserContext.setCurrentUser 事件流: 进入, user=" + user);
        CURRENT_USER.set(user);
    }

    /**
     * 获取当前用户
     */
    public static CurrentUser getCurrentUser() {
        log.info("UserContext.getCurrentUser 事件流: 进入");
        CurrentUser result; // 事件流日志临时变量
        result = CURRENT_USER.get();
        log.info("UserContext.getCurrentUser 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 清除当前用户（必须在请求结束后调用）
     */
    public static void clear() {
        log.info("UserContext.clear 事件流: 进入");
        CURRENT_USER.remove();
    }

    /**
     * 当前用户信息
     */
    public static class CurrentUser {
        private final Integer userId;
        private final String phone;
        private final Integer role;

        public CurrentUser(Integer userId, String phone, Integer role) {
            this.userId = userId;
            this.phone = phone;
            this.role = role;
        }

        public Integer getUserId() { return userId; }
        public String getPhone() { return phone; }
        public Integer getRole() { return role; }

        @Override
        public String toString() {
            log.info("UserContext.toString 事件流: 进入");
            String result; // 事件流日志临时变量
            result = "CurrentUser{userId=" + userId + ", phone='" + phone + "', role=" + role + "}";
            log.info("UserContext.toString 事件流: 返回, 结果: " + result);
            return result;
        }
    }
}
