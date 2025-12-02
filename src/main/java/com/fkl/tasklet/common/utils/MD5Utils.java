package com.fkl.tasklet.common.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Utils {
    /**
     * 使用 MD5 对原始密码 + 盐值进行加密
     */
    public static String encryptWithSalt(String password, String salt) {
        String saltedPassword = password + salt;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(saltedPassword.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 加密失败", e);
        }
    }

    /**
     * 验证用户输入的密码是否匹配加密后的密码
     *
     * @param inputPassword 用户输入的密码
     * @param salt          数据库中存储的盐值
     * @param storedPassword 数据库中存储的加密后的密码
     * @return 是否匹配
     */
    public static boolean verifyPassword(String inputPassword, String salt, String storedPassword) {
        String encrypted = encryptWithSalt(inputPassword, salt);
        return encrypted.equalsIgnoreCase(storedPassword);
    }
}