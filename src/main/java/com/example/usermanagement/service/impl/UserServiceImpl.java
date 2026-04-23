package com.example.usermanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.usermanagement.dto.LoginDTO;
import com.example.usermanagement.dto.RegisterDTO;
import com.example.usermanagement.dto.UserCreateDTO;
import com.example.usermanagement.dto.UserUpdateDTO;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.BusinessException;
import com.example.usermanagement.mapper.UserMapper;
import com.example.usermanagement.service.UserService;
import com.example.usermanagement.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public User register(RegisterDTO registerDTO) {
        if (isUsernameExists(registerDTO.getUsername(), null)) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);

        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

        save(user);

        user.setPassword(null);
        log.info("用户注册成功: username={}", user.getUsername());
        return user;
    }

    @Override
    public String login(LoginDTO loginDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = getOne(wrapper);

        if (user == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        log.info("用户登录成功: username={}", user.getUsername());
        return token;
    }

    @Override
    public User createUser(UserCreateDTO userCreateDTO) {
        if (isUsernameExists(userCreateDTO.getUsername(), null)) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(userCreateDTO, user);

        user.setPassword(passwordEncoder.encode(userCreateDTO.getPassword()));

        save(user);

        user.setPassword(null);
        log.info("新增用户成功: username={}", user.getUsername());
        return user;
    }

    @Override
    public User getUserById(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public Page<User> getUserPage(Integer pageNum, Integer pageSize, String username) {
        Page<User> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username)
                    .or().like(User::getNickname, username);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> result = page(page, wrapper);

        result.getRecords().forEach(user -> user.setPassword(null));

        return result;
    }

    @Override
    public User updateUser(UserUpdateDTO userUpdateDTO) {
        User existingUser = getById(userUpdateDTO.getId());
        if (existingUser == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (StringUtils.hasText(userUpdateDTO.getUsername())) {
            if (!userUpdateDTO.getUsername().equals(existingUser.getUsername())) {
                if (isUsernameExists(userUpdateDTO.getUsername(), userUpdateDTO.getId())) {
                    throw new BusinessException(400, "用户名已存在");
                }
            }
        }

        User user = new User();
        user.setId(userUpdateDTO.getId());

        if (StringUtils.hasText(userUpdateDTO.getUsername())) {
            user.setUsername(userUpdateDTO.getUsername());
        }
        if (StringUtils.hasText(userUpdateDTO.getPassword())) {
            user.setPassword(passwordEncoder.encode(userUpdateDTO.getPassword()));
        }
        if (StringUtils.hasText(userUpdateDTO.getNickname())) {
            user.setNickname(userUpdateDTO.getNickname());
        }
        if (StringUtils.hasText(userUpdateDTO.getPhone())) {
            user.setPhone(userUpdateDTO.getPhone());
        }

        updateById(user);

        User updatedUser = getById(userUpdateDTO.getId());
        updatedUser.setPassword(null);

        log.info("修改用户成功: userId={}", userUpdateDTO.getId());
        return updatedUser;
    }

    @Override
    public boolean deleteUser(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        boolean result = removeById(id);
        log.info("删除用户成功: userId={}", id);
        return result;
    }

    @Override
    public boolean isUsernameExists(String username, Long excludeId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);

        if (excludeId != null) {
            wrapper.ne(User::getId, excludeId);
        }

        return count(wrapper) > 0;
    }
}
