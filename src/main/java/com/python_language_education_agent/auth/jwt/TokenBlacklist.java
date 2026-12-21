package com.python_language_education_agent.auth.jwt;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单（内存实现）
 * <p>
 * 登出的 Token 加入黑名单，后续请求携带黑名单中的 Token 将被拒绝。
 * 单机内存实现，多实例部署或需要持久化时可替换为 Redis。
 */
@Component
public class TokenBlacklist {

    private final Set<String> blacklist = ConcurrentHashMap.newKeySet();

    /**
     * 将 Token 加入黑名单
     */
    public void add(String token) {
        if (token != null && !token.isBlank()) {
            blacklist.add(token);
        }
    }

    /**
     * 判断 Token 是否在黑名单中
     */
    public boolean contains(String token) {
        return token != null && blacklist.contains(token);
    }
}
