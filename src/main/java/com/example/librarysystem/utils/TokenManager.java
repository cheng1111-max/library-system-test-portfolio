package com.example.librarysystem.utils;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 管理器
 * 用 token 代替传统的 HttpSession，实现：
 * 1. 同一个浏览器不同标签页可以登录不同账号，互不干扰
 * 2. 每次登录都会生成一个全新的唯一 token
 * 3. token 有过期时间，需定期清理（这里简化为24小时）
 *
 * 存储结构：
 *   token-string → { type: "reader"|"admin", user: 读者/管理员对象, expireAt: 过期时间 }
 */
@Component
public class TokenManager {

    // 用 ConcurrentHashMap 存储：key = token, value = TokenInfo
    private final Map<String, TokenInfo<?>> tokenStore = new ConcurrentHashMap<>();

    // token 过期时间：24 小时
    private static final long EXPIRE_MS = 24 * 60 * 60 * 1000L;

    /**
     * 为读者创建一个 token
     */
    public String createReaderToken(Object readerUser) {
        String token = PasswordUtil.generateToken();
        TokenInfo<Object> info = new TokenInfo<>("reader", readerUser);
        tokenStore.put(token, info);
        return token;
    }

    /**
     * 为管理员创建一个 token
     */
    public String createAdminToken(Object adminUser) {
        String token = PasswordUtil.generateToken();
        TokenInfo<Object> info = new TokenInfo<>("admin", adminUser);
        tokenStore.put(token, info);
        return token;
    }

    /**
     * 根据 token 获取读者信息（如果是读者 token）
     */
    public Object getReaderUser(String token) {
        if (token == null || token.isEmpty()) return null;
        TokenInfo<?> info = tokenStore.get(token);
        if (info == null) return null;
        if (info.isExpired()) {
            tokenStore.remove(token);
            return null;
        }
        if (!"reader".equals(info.type)) return null;
        return info.user;
    }

    /**
     * 根据 token 获取管理员信息（如果是管理员 token）
     */
    public Object getAdminUser(String token) {
        if (token == null || token.isEmpty()) return null;
        TokenInfo<?> info = tokenStore.get(token);
        if (info == null) return null;
        if (info.isExpired()) {
            tokenStore.remove(token);
            return null;
        }
        if (!"admin".equals(info.type)) return null;
        return info.user;
    }

    /**
     * 获取任何类型的用户（不管是读者还是管理员）
     */
    public Object getUser(String token) {
        if (token == null || token.isEmpty()) return null;
        TokenInfo<?> info = tokenStore.get(token);
        if (info == null) return null;
        if (info.isExpired()) {
            tokenStore.remove(token);
            return null;
        }
        return info.user;
    }

    /**
     * 注销一个 token（用户登出）
     */
    public void removeToken(String token) {
        if (token != null) tokenStore.remove(token);
    }

    /**
     * 获取 token 的类型："reader" / "admin" / null
     */
    public String getType(String token) {
        if (token == null || token.isEmpty()) return null;
        TokenInfo<?> info = tokenStore.get(token);
        if (info == null || info.isExpired()) return null;
        return info.type;
    }

    /**
     * 从 HTTP 请求的各种可能位置提取 token：
     * 1) Header "Authorization" / "token"
     * 2) URL 参数 "?token=xxx"
     * 3) Body 中的 token 字段（由 Controller 直接传进来）
     */
    public static String extractToken(String headerAuth, String headerToken, String paramToken) {
        if (headerAuth != null && !headerAuth.isEmpty()) return headerAuth;
        if (headerToken != null && !headerToken.isEmpty()) return headerToken;
        if (paramToken != null && !paramToken.isEmpty()) return paramToken;
        return null;
    }

    /**
     * 内部类：存储 token 对应的用户信息和过期时间
     */
    private static class TokenInfo<T> {
        String type;        // "reader" 或 "admin"
        T user;             // 用户对象
        long expireAt;      // 过期时间戳

        TokenInfo(String type, T user) {
            this.type = type;
            this.user = user;
            this.expireAt = System.currentTimeMillis() + EXPIRE_MS;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireAt;
        }
    }
}
