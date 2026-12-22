package com.python_language_education_agent.auth.jwt;

import lombok.extern.slf4j.Slf4j;
import com.python_language_education_agent.auth.config.JwtProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 */
@Component
@Slf4j
public class JwtUtil {

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;
    private final TokenBlacklist tokenBlacklist;

    public JwtUtil(JwtProperties jwtProperties, TokenBlacklist tokenBlacklist) {
        this.jwtProperties = jwtProperties;
        this.tokenBlacklist = tokenBlacklist;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 Token
     *
     * @param userId 用户 ID
     * @param phone  手机号
     * @param role   角色
     * @return JWT Token
     */
    public String generateToken(Integer userId, String phone, Integer role) {
        log.info("JwtUtil.generateToken 事件流: 进入, userId=" + userId + ", phone=" + phone + ", role=" + role);
        String result; // 事件流日志临时变量
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("phone", phone);
        claims.put("role", role);

        result = Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(userId))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
        log.info("JwtUtil.generateToken 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 解析 Token
     *
     * @param token JWT Token
     * @return Claims
     */
    public Claims parseToken(String token) {
        log.info("JwtUtil.parseToken 事件流: 进入, token=[已脱敏]");
        Claims result; // 事件流日志临时变量
        result = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        log.info("JwtUtil.parseToken 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 验证 Token（签名有效、未过期、不在黑名单）
     *
     * @param token JWT Token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        log.info("JwtUtil.validateToken 事件流: 进入, token=[已脱敏]");
        boolean result; // 事件流日志临时变量
        try {
            if (tokenBlacklist.contains(token)) {
                result = false;
                log.info("JwtUtil.validateToken 事件流: 返回, 结果: " + result);
                return result;
            }
            parseToken(token);
            result = true;
            log.info("JwtUtil.validateToken 事件流: 返回, 结果: " + result);
            return result;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("JwtUtil.validateToken 执行出错: " + e.getMessage(), e);
            result = false;
            log.info("JwtUtil.validateToken 事件流: 返回, 结果: " + result);
            return result;
        }
    }

    /**
     * 将 Token 加入黑名单（登出）
     */
    public void invalidateToken(String token) {
        log.info("JwtUtil.invalidateToken 事件流: 进入, token=[已脱敏]");
        tokenBlacklist.add(token);
    }

    /**
     * 从 Token 中获取用户 ID
     */
    public Integer getUserId(String token) {
        log.info("JwtUtil.getUserId 事件流: 进入, token=[已脱敏]");
        Integer result; // 事件流日志临时变量
        Claims claims = parseToken(token);
        result = claims.get("userId", Integer.class);
        log.info("JwtUtil.getUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 从 Token 中获取手机号
     */
    public String getPhone(String token) {
        log.info("JwtUtil.getPhone 事件流: 进入, token=[已脱敏]");
        String result; // 事件流日志临时变量
        Claims claims = parseToken(token);
        result = claims.get("phone", String.class);
        log.info("JwtUtil.getPhone 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 从 Token 中获取角色
     */
    public Integer getRole(String token) {
        log.info("JwtUtil.getRole 事件流: 进入, token=[已脱敏]");
        Integer result; // 事件流日志临时变量
        Claims claims = parseToken(token);
        result = claims.get("role", Integer.class);
        log.info("JwtUtil.getRole 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 从 Token 中获取过期时间
     */
    public Date getExpiration(String token) {
        log.info("JwtUtil.getExpiration 事件流: 进入, token=[已脱敏]");
        Date result; // 事件流日志临时变量
        Claims claims = parseToken(token);
        result = claims.getExpiration();
        log.info("JwtUtil.getExpiration 事件流: 返回, 结果: " + result);
        return result;
    }
}
