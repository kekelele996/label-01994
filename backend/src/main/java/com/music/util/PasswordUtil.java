package com.music.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {
    
    private static final BCryptPasswordEncoder BCRYPT_ENCODER = new BCryptPasswordEncoder();
    
    /**
     * 使用 BCrypt 加密密码
     */
    public static String encode(String password) {
        return BCRYPT_ENCODER.encode(password);
    }
    
    /**
     * 验证密码
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return BCRYPT_ENCODER.matches(rawPassword, encodedPassword);
    }
}
