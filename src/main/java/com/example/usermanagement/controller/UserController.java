package com.example.usermanagement.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.usermanagement.common.Result;
import com.example.usermanagement.dto.UserCreateDTO;
import com.example.usermanagement.dto.UserUpdateDTO;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 * 处理用户的增删改查等管理接口
 * 需要JWT认证才能访问
 */
@Tag(name = "用户管理接口", description = "用户管理相关接口，需要登录认证")
@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "Bearer")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "新增用户", description = "创建新用户")
    @PostMapping
    public Result<User> createUser(@Valid @RequestBody UserCreateDTO userCreateDTO) {
        User user = userService.createUser(userCreateDTO);
        return Result.success("创建成功", user);
    }

    @Operation(summary = "根据ID查询用户", description = "根据用户ID获取用户详情")
    @GetMapping("/{id}")
    public Result<User> getUserById(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    @Operation(summary = "分页查询用户列表", description = "分页获取用户列表，支持按用户名/昵称模糊查询")
    @GetMapping
    public Result<Page<User>> getUserPage(
            @Parameter(description = "页码，从1开始")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "搜索关键词（用户名/昵称）")
            @RequestParam(required = false) String keyword) {
        Page<User> page = userService.getUserPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    @Operation(summary = "修改用户信息", description = "修改用户的基本信息")
    @PutMapping
    public Result<User> updateUser(@Valid @RequestBody UserUpdateDTO userUpdateDTO) {
        User user = userService.updateUser(userUpdateDTO);
        return Result.success("修改成功", user);
    }

    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }
}
