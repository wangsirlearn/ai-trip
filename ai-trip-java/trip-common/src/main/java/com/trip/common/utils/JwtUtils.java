package com.trip.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成和解析JSON Web Token
 */
public class JwtUtils {

    /** 生成HS256算法的密钥 */
    private static final SecretKey KEY = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
    /** Token有效期：24小时（毫秒） */
    private static final long EXPIRE = 24 * 60 * 60 * 1000L;

    /**
     * 创建Token（简化版）
     * @param userId 用户ID
     * @param username 用户名
     * @return JWT Token字符串
     */
    public static String createToken(Long userId, String username) {
        return createToken(Map.of("userId", userId.toString(), "username", username));
    }

    /**
     * 创建Token（完整版）
     * @param claims 自定义Claims数据
     * @return JWT Token字符串
     */
    public static String createToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(KEY)
                .compact();
    }

    /**
     * 解析Token
     * @param token JWT Token字符串
     * @return Claims对象（包含用户信息）
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从Token中获取用户ID
     * @param token JWT Token字符串
     * @return 用户ID
     */
    public static Long getUserId(String token) {
        Object userId = parseToken(token).get("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        }
        return Long.parseLong(userId.toString());
    }

    /**
     * 从Token中获取用户名
     * @param token JWT Token字符串
     * @return 用户名
     */
    public static String getUsername(String token) {
        return parseToken(token).get("username", String.class);
    }

    /**
     * 检查Token是否过期
     * @param token JWT Token字符串
     * @return true=已过期 false=未过期
     */
    public static boolean isExpired(String token) {
        try {
            Date expiration = parseToken(token).getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}