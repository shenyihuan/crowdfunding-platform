package com.example.crowdfunding.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 *
 * @author crowdfunding contributors
 * @date 2025-10-10
 */
public class MD5Utils {
    
    /**
     * MD5加密
     *
     * @param str 待加密字符串
     * @return 加密后的字符串（32位小写）
     */
    public static String encrypt(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }
    
    /**
     * 验证密码
     *
     * @param inputPassword 用户输入的密码
     * @param dbPassword 数据库中的密码（已加密）
     * @return 是否匹配
     */
    public static boolean verify(String inputPassword, String dbPassword) {
        return encrypt(inputPassword).equals(dbPassword);
    }
    
}

