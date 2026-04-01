package com.music.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("密码工具类测试")
class PasswordUtilTest {

    @Test
    @DisplayName("密码加密")
    void encode_Success() {
        String password = "password123";
        String encoded = PasswordUtil.encode(password);
        
        assertNotNull(encoded);
        assertNotEquals(password, encoded);
        // BCrypt 哈希以 $2 开头
        assertTrue(encoded.startsWith("$2"));
    }

    @Test
    @DisplayName("密码验证成功")
    void matches_Success() {
        String password = "password123";
        String encoded = PasswordUtil.encode(password);
        
        assertTrue(PasswordUtil.matches(password, encoded));
    }

    @Test
    @DisplayName("密码验证失败")
    void matches_Failure() {
        String password = "password123";
        String wrongPassword = "wrongpassword";
        String encoded = PasswordUtil.encode(password);
        
        assertFalse(PasswordUtil.matches(wrongPassword, encoded));
    }

    @Test
    @DisplayName("BCrypt每次加密结果不同（随机盐）")
    void encode_SamePassword_DifferentResult() {
        String password = "password123";
        String encoded1 = PasswordUtil.encode(password);
        String encoded2 = PasswordUtil.encode(password);
        
        // BCrypt 使用随机盐，每次加密结果不同
        assertNotEquals(encoded1, encoded2);
        // 但都能验证通过
        assertTrue(PasswordUtil.matches(password, encoded1));
        assertTrue(PasswordUtil.matches(password, encoded2));
    }

    @Test
    @DisplayName("空密码处理")
    void encode_EmptyPassword() {
        String encoded = PasswordUtil.encode("");
        assertNotNull(encoded);
        assertTrue(encoded.startsWith("$2"));
    }
}
