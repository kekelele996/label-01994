package com.music.service;

import com.music.common.BusinessException;
import com.music.dto.LoginDTO;
import com.music.dto.RegisterDTO;
import com.music.entity.User;
import com.music.mapper.UserMapper;
import com.music.util.JwtUtil;
import com.music.util.PasswordUtil;
import com.music.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务测试")
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private LoginDTO loginDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(PasswordUtil.encode("password123"));
        testUser.setNickname("Test User");
        testUser.setRole(0);
        testUser.setStatus(1);

        loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("password123");
        loginDTO.setClientType("user");
    }

    @Test
    @DisplayName("用户登录成功")
    void login_Success() {
        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(jwtUtil.generateToken(anyLong(), anyString(), anyInt())).thenReturn("test-token");

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("test-token", result.getToken());
        assertEquals("testuser", result.getUsername());
        verify(userMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("用户名不存在登录失败")
    void login_UserNotFound() {
        when(userMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginDTO));
        
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("密码错误登录失败")
    void login_WrongPassword() {
        loginDTO.setPassword("wrongpassword");
        when(userMapper.selectOne(any())).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginDTO));
        
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("账号被禁用登录失败")
    void login_AccountDisabled() {
        testUser.setStatus(0);
        when(userMapper.selectOne(any())).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginDTO));
        
        assertEquals("账号已被禁用", exception.getMessage());
    }

    @Test
    @DisplayName("普通用户登录管理后台失败")
    void login_UserCannotAccessAdmin() {
        loginDTO.setClientType("admin");
        when(userMapper.selectOne(any())).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginDTO));
        
        assertEquals("您没有管理后台访问权限", exception.getMessage());
    }

    @Test
    @DisplayName("管理员登录用户端失败")
    void login_AdminCannotAccessUser() {
        testUser.setRole(1);
        loginDTO.setClientType("user");
        when(userMapper.selectOne(any())).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginDTO));
        
        assertEquals("管理员账号请使用管理后台登录", exception.getMessage());
    }

    @Test
    @DisplayName("用户注册成功")
    void register_Success() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("password123");
        registerDTO.setNickname("New User");

        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any())).thenReturn(1);

        assertDoesNotThrow(() -> authService.register(registerDTO));
        verify(userMapper, times(1)).insert(any());
    }

    @Test
    @DisplayName("用户名已存在注册失败")
    void register_UsernameExists() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("existinguser");
        registerDTO.setPassword("password123");

        when(userMapper.selectCount(any())).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.register(registerDTO));
        
        assertEquals("用户名已存在", exception.getMessage());
    }
}
