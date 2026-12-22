package com.python_language_education_agent.auth.jwt;

import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class TokenBlacklist {

    private final Set<String> blacklist = ConcurrentHashMap.newKeySet();

    /**
     * 将 Token 加入黑名单
     */
    public void add(String token) {
        log.info("TokenBlacklist.add 事件流: 进入, token=[已脱敏]");
        if (token != null && !token.isBlank()) {
            blacklist.add(token);
        }
        log.info("TokenBlacklist.add 事件流: 完成");
    }

    /**
     * 判断 Token 是否在黑名单中
     */
    public boolean contains(String token) {
        log.info("TokenBlacklist.contains 事件流: 进入, token=[已脱敏]");
        boolean result; // 事件流日志临时变量
        result = token != null && blacklist.contains(token);
        log.info("TokenBlacklist.contains 事件流: 返回, 结果: " + result);
        return result;
    }
}
