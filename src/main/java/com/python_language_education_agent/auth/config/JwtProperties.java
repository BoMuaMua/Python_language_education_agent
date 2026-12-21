package com.python_language_education_agent.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性
 */
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** 签名密钥（至少 32 字符） */
    private String secret = "your-256-bit-secret-key-change-in-production-must-be-at-least-32-chars";

    /** 过期时间（毫秒），默认 24 小时 */
    private Long expiration = 86400000L;

    /** Token 请求头名称 */
    private String header = "Authorization";

    /** Token 前缀 */
    private String prefix = "Bearer ";

    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    public Long getExpiration() { return expiration; }
    public void setExpiration(Long expiration) { this.expiration = expiration; }

    public String getHeader() { return header; }
    public void setHeader(String header) { this.header = header; }

    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
}
