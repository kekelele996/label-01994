package com.music.controller;

import com.music.annotation.Log;
import com.music.common.PageResult;
import com.music.common.Result;
import com.music.dto.AdminDTO;
import com.music.entity.User;
import com.music.service.UserService;
import com.music.vo.UserVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping
    public Result<PageResult<UserVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role) {
        return Result.success(userService.getPage(page, size, keyword, role));
    }
    
    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }
    
    @PostMapping
    @Log(module = "用户管理", action = "创建管理员")
    public Result<Void> create(@RequestBody AdminDTO dto) {
        userService.createAdmin(dto);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @Log(module = "用户管理", action = "更新用户")
    public Result<Void> update(@PathVariable Long id, @RequestBody AdminDTO dto) {
        userService.updateAdmin(id, dto);
        return Result.success();
    }
    
    @PutMapping("/{id}/status")
    @Log(module = "用户管理", action = "更新用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    @Log(module = "用户管理", action = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }
}
