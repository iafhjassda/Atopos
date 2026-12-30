package com.univ.grade.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 口令摘要工具：固定盐值 + MD5，避免数据库中出现明文口令
 */
public final class PasswordUtil {

    private static final String SALT = "grade@2026#";

    private PasswordUtil() {
    }

    public static String encode(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest((SALT + raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("口令摘要计算失败", e);
        }
    }
}

