package com.example.usermanagement.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.usermanagement.dto.LoginDTO;
import com.example.usermanagement.dto.RegisterDTO;
import com.example.usermanagement.dto.UserCreateDTO;
import com.example.usermanagement.dto.UserUpdateDTO;
import com.example.usermanagement.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * 
     * @param registerDTO 注册参数
     * @return 注册成功的用户信息（不包含密码）
     */
    User register(RegisterDTO registerDTO);

    /**
     * 用户登录
     * 
     * @param loginDTO 登录参数
     * @return JWT Token
     */
    String login(LoginDTO loginDTO);

    /**
     * 新增用户（管理接口
     * 
     * @param userCreateDTO 用户参数
     * @return 新增的用户信息
     */
    User createUser(UserCreateDTO userCreateDTO);

    /**
     * 根据ID查询用户
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 分页查询用户列表
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param username 用户名（模糊查询，可为空）
     * @return 分页结果
     */
    Page<User> getUserPage(Integer pageNum, Integer pageSize, String username);

    /**
     * 修改用户信息
     * 
     * @param userUpdateDTO 修改参数
     * @return 修改后的用户信息
     */
    User updateUser(UserUpdateDTO userUpdateDTO);

    /**
     * 删除用户
     * 
     * @param id 用户ID
     * @return 是否删除成功
     */
    boolean deleteUser(Long id);

    /**
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @param excludeId 排除的用户ID（修改时使用）
     * @return 是否存在
     */
    boolean isUsernameExists(String username, Long excludeId);
}
