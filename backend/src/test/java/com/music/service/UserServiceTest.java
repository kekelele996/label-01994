package com.music.service;

import com.music.common.BusinessException;
import com.music.common.Constants;
import com.music.dto.AdminDTO;
import com.music.entity.User;
import com.music.mapper.UserMapper;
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
@DisplayName("用户服务测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User adminUser;
    private User normalUser;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setRole(Constants.ROLE_ADMIN);
        adminUser.setStatus(Constants.STATUS_ENABLED);

        normalUser = new User();
        normalUser.setId(2L);
        normalUser.setUsername("user");
        normalUser.setRole(Constants.ROLE_USER);
        normalUser.setStatus(Constants.STATUS_ENABLED);
    }

    @Test
    @DisplayName("不能删除admin账号")
    void delete_CannotDeleteAdmin() {
        when(userMapper.selectById(1L)).thenReturn(adminUser);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.delete(1L));
        
        assertEquals("不能删除超级管理员账号", exception.getMessage());
        verify(userMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("不能禁用admin账号")
    void updateStatus_CannotDisableAdmin() {
        when(userMapper.selectById(1L)).thenReturn(adminUser);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.updateStatus(1L, Constants.STATUS_DISABLED));
        
        assertEquals("不能禁用超级管理员账号", exception.getMessage());
        verify(userMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("可以删除普通用户")
    void delete_CanDeleteNormalUser() {
        when(userMapper.selectById(2L)).thenReturn(normalUser);
        when(userMapper.deleteById(2L)).thenReturn(1);

        assertDoesNotThrow(() -> userService.delete(2L));
        verify(userMapper, times(1)).deleteById(2L);
    }

    @Test
    @DisplayName("可以禁用普通用户")
    void updateStatus_CanDisableNormalUser() {
        when(userMapper.selectById(2L)).thenReturn(normalUser);
        when(userMapper.updateById(any())).thenReturn(1);

        assertDoesNotThrow(() -> userService.updateStatus(2L, Constants.STATUS_DISABLED));
        verify(userMapper, times(1)).updateById(any());
    }

    @Test
    @DisplayName("创建管理员成功")
    void createAdmin_Success() {
        AdminDTO dto = new AdminDTO();
        dto.setUsername("newadmin");
        dto.setPassword("password123");
        dto.setRole(Constants.ROLE_ADMIN);

        when(userMapper.selectCount(any())).thenReturn(0L);
        when(userMapper.insert(any())).thenReturn(1);

        assertDoesNotThrow(() -> userService.createAdmin(dto));
        verify(userMapper, times(1)).insert(any());
    }

    @Test
    @DisplayName("用户名已存在创建失败")
    void createAdmin_UsernameExists() {
        AdminDTO dto = new AdminDTO();
        dto.setUsername("existinguser");
        dto.setPassword("password123");

        when(userMapper.selectCount(any())).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.createAdmin(dto));
        
        assertEquals("用户名已存在", exception.getMessage());
    }

    @Test
    @DisplayName("删除不存在的用户")
    void delete_UserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.delete(999L));
        
        assertEquals("用户不存在", exception.getMessage());
    }
}
