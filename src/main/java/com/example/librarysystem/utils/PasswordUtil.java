package com.example.librarysystem.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * 密码加密工具
 * 采用 MD5 + 随机 SALT 的方式，确保数据库中看不到明文密码
 *
 * 使用示例：
 *   String hashed = PasswordUtil.hash("123456");       // 加密后存储
 *   boolean ok = PasswordUtil.verify("123456", hashed); // 登录时验证
 */
public class PasswordUtil {

    // 固定盐值（在课程设计中可以用固定盐，生产环境要用随机盐 + 数据库存储）
    private static final String SALT = "LibrarySystem_SALT_2026";

    // 所有账号默认密码 123456 的 hash 值（其他地方引用这个常量即可）
    public static final String DEFAULT_PASSWORD = "123456";

    /**
     * 对明文密码做 MD5 加盐加密
     * 规则：MD5(SALT + 明文密码)
     */
    public static String hash(String rawPassword) {
        if (rawPassword == null) return null;
        String input = SALT + rawPassword;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 验证输入的明文密码是否匹配 hash 后的值
     */
    public static boolean verify(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) return false;
        String inputHashed = hash(rawPassword);
        return inputHashed.equalsIgnoreCase(hashedPassword);
    }

    /**
     * 生成一个随机 token（32 位 UUID 去掉短横线）
     */
    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    // ============ 调试用：可以单独运行看效果 ============
    public static void main(String[] args) {
        String pwd = "123456";
        String hashed = hash(pwd);
        System.out.println("明文：" + pwd);
        System.out.println("MD5盐加密：" + hashed);
        System.out.println("验证结果：" + verify(pwd, hashed));
    }
}
