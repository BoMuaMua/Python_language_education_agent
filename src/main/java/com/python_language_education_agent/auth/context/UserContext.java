package com.python_language_education_agent.auth.context;

/**
 * 当前用户上下文（ThreadLocal）
 */
public class UserContext {

    private static final ThreadLocal<CurrentUser> CURRENT_USER = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(CurrentUser user) {
        CURRENT_USER.set(user);
    }

    /**
     * 获取当前用户
     */
    public static CurrentUser getCurrentUser() {
        return CURRENT_USER.get();
    }

    /**
     * 清除当前用户（必须在请求结束后调用）
     */
    public static void clear() {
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
            return "CurrentUser{userId=" + userId + ", phone='" + phone + "', role=" + role + "}";
        }
    }
}
