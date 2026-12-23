package com.python_language_education_agent.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * Redis 连接配置
 * 连接信息从统一配置 config/app-config.json (加密副本 app-config.enc.json) 读取,
 * application.yml 中不再保留明文 spring.data.redis。
 * 配置文件缺失时回退到 application.yml 的 spring.data.redis (兼容旧部署)。
 */
@Configuration
public class DbRedisConfig {

    private static final Logger log = LoggerFactory.getLogger(DbRedisConfig.class);

    private final AppConfigLoader appConfigLoader;
    private final RedisProperties redisProperties;

    public DbRedisConfig(AppConfigLoader appConfigLoader, RedisProperties redisProperties) {
        this.appConfigLoader = appConfigLoader;
        this.redisProperties = redisProperties;
        log.info("DbRedisConfig 初始化: 进入");
    }

    /**
     * Redis 连接工厂: 优先用统一加密配置 (app-config.json), 缺失时回退 application.yml 的 spring.data.redis。
     * 覆盖 Spring Boot 默认的 RedisAutoConfiguration 连接工厂。
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        log.info("DbRedisConfig.redisConnectionFactory 事件流: 进入");
        RedisConnectionFactory result; // 事件流日志临时变量
        AppConfig cfg = appConfigLoader.getConfig();

        String host;
        int port;
        String password;
        int database;

        if (cfg != null && cfg.getRedisHost() != null && !cfg.getRedisHost().isBlank()) {
            host = cfg.getRedisHost();
            port = cfg.getRedisPort() != null ? cfg.getRedisPort() : 6379;
            password = cfg.getRedisPassword();
            database = cfg.getRedisDatabase() != null ? cfg.getRedisDatabase() : 0;
            log.info("Redis 使用统一加密配置 app-config.json: host=" + host + ", port=" + port + ", database=" + database);
        } else {
            // 回退: application.yml 的 spring.data.redis
            host = redisProperties.getHost();
            port = redisProperties.getPort();
            password = redisProperties.getPassword();
            database = redisProperties.getDatabase();
            log.warn("统一配置缺失, Redis 回退到 application.yml 的 spring.data.redis: host=" + host + ", port=" + port);
        }

        RedisStandaloneConfiguration standalone = new RedisStandaloneConfiguration();
        standalone.setHostName(host);
        standalone.setPort(port);
        standalone.setDatabase(database);
        if (password != null && !password.isBlank()) {
            standalone.setPassword(password);
        }

        result = new LettuceConnectionFactory(standalone);
        log.info("DbRedisConfig.redisConnectionFactory 事件流: 返回, 结果: LettuceConnectionFactory 初始化完成");
        return result;
    }
}