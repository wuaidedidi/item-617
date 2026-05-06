package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.PageResult;
import com.library.dto.*;
import com.library.entity.User;
import com.library.exception.BusinessException;
import com.library.mapper.UserMapper;
import com.library.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务
 */
@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 用户注册
     */
    @Transactional
    public void register(RegisterDTO dto) {
        // 检查用户名是否已存在
        User existUser = userMapper.findByUsername(dto.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRoleId(2); // 默认普通用户
        user.setStatus(1); // 默认启用
        
        userMapper.insert(user);
        logger.info("用户注册成功: {}", dto.getUsername());
    }
    
    /**
     * 用户登录
     */
    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername());
        
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", getUserInfo(user));
        
        logger.info("用户登录成功: {}", dto.getUsername());
        return result;
    }
    
    /**
     * 获取当前用户信息
     */
    public Map<String, Object> getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return getUserInfo(user);
    }
    
    /**
     * 更新个人信息
     */
    @Transactional
    public void updateProfile(Long userId, ProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAvatar(dto.getAvatar());
        
        userMapper.updateById(user);
        logger.info("用户信息更新成功: {}", user.getUsername());
    }
    
    /**
     * 修改密码
     */
    @Transactional
    public void updatePassword(Long userId, PasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        logger.info("用户密码修改成功: {}", user.getUsername());
    }
    
    /**
     * 分页查询用户列表 (管理员)
     */
    public PageResult<User> getUserList(Integer page, Integer size, String username, Integer status) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            wrapper.like(User::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        // 清除密码
        result.getRecords().forEach(u -> u.setPassword(null));
        
        return PageResult.of(result);
    }
    
    /**
     * 获取用户详情 (管理员)
     */
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }
    
    /**
     * 新增用户 (管理员)
     */
    @Transactional
    public void createUser(UserDTO dto) {
        // 验证必填字段
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        
        User existUser = userMapper.findByUsername(dto.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        if (user.getRoleId() == null) {
            user.setRoleId(2);
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        userMapper.insert(user);
        logger.info("管理员创建用户: {}", dto.getUsername());
    }
    
    /**
     * 更新用户 (管理员)
     */
    @Transactional
    public void updateUser(Long id, UserDTO dto, Long currentUserId) {
        // 验证必填字段
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 防止管理员修改自己的角色
        if (id.equals(currentUserId) && dto.getRoleId() != null && !dto.getRoleId().equals(user.getRoleId())) {
            throw new BusinessException("不能修改自己的角色");
        }
        
        // 检查用户名是否被其他用户使用
        if (!user.getUsername().equals(dto.getUsername())) {
            User existUser = userMapper.findByUsername(dto.getUsername());
            if (existUser != null) {
                throw new BusinessException("用户名已存在");
            }
        }
        
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        // 如果是编辑自己，保持原角色
        if (!id.equals(currentUserId)) {
            user.setRoleId(dto.getRoleId());
        }
        user.setStatus(dto.getStatus());
        
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        
        userMapper.updateById(user);
        logger.info("管理员更新用户: {}", user.getUsername());
    }
    
    /**
     * 删除用户 (管理员)
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getRoleId() == 1) {
            throw new BusinessException("不能删除管理员用户");
        }
        
        userMapper.deleteById(id);
        logger.info("管理员删除用户: {}", user.getUsername());
    }
    
    /**
     * 更新用户状态 (管理员)
     */
    @Transactional
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getRoleId() == 1) {
            throw new BusinessException("不能修改管理员状态");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
        logger.info("管理员更新用户状态: {} -> {}", user.getUsername(), status);
    }
    
    /**
     * 获取用户总数
     */
    public long getUserCount() {
        return userMapper.selectCount(null);
    }
    
    private Map<String, Object> getUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("email", user.getEmail());
        info.put("phone", user.getPhone());
        info.put("avatar", user.getAvatar());
        info.put("roleId", user.getRoleId());
        info.put("roleName", user.getRoleId() == 1 ? "管理员" : "普通用户");
        info.put("status", user.getStatus());
        return info;
    }
}
