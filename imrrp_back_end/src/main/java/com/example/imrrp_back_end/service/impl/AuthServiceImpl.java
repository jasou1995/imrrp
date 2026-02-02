package com.example.imrrp_back_end.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.example.imrrp_back_end.dto.AdminLoginDTO;
import com.example.imrrp_back_end.dto.AdminLoginResponseDTO;
import com.example.imrrp_back_end.dto.LoginDTO;
import com.example.imrrp_back_end.dto.LoginResponseDTO;
import com.example.imrrp_back_end.entity.Admin;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.service.AdminService;
import com.example.imrrp_back_end.service.AuthService;
import com.example.imrrp_back_end.service.UserService;
import com.example.imrrp_back_end.util.JwtUtil;
import com.example.imrrp_back_end.util.PasswordUtil;
import com.example.imrrp_back_end.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类（统一处理用户与管理员认证）
 *
 * @author YMJ
 */
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Value("${jwt.expiration:86400000}")
    private Long expiration;
    
    private static final String REDIS_TOKEN_PREFIX = "token:";
    private static final String REDIS_USER_PREFIX = "user:";
    private static final String REDIS_ADMIN_TOKEN_PREFIX = "admin:token:";
    private static final String REDIS_ADMIN_PREFIX = "admin:";
    
    @Override
    public LoginResponseDTO login(LoginDTO loginDTO) {
        // 查询用户
        User user = userService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 校验密码
        if (!PasswordUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查账号状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        // 将 token 与用户信息缓存到 Redis
        long expireSeconds = expiration / 1000;
        redisUtil.set(REDIS_TOKEN_PREFIX + token, user.getId(), expireSeconds, TimeUnit.SECONDS);
        redisUtil.set(REDIS_USER_PREFIX + user.getId(), JSONObject.toJSONString(user), expireSeconds, TimeUnit.SECONDS);
        
        // 更新最后登录信息
        userService.updateLastLoginInfo(user.getId());
        
        // 构建响应
        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(token);
        response.setUserInfo(userService.convertToUserInfoDTO(user));
        
        return response;
    }
    
    @Override
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            // 从 Redis 移除 token
            redisUtil.delete(REDIS_TOKEN_PREFIX + token);
            
            // 根据 token 获取用户 ID 并删除缓存信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId != null) {
                redisUtil.delete(REDIS_USER_PREFIX + userId);
            }
        }
    }
    
    @Override
    public AdminLoginResponseDTO adminLogin(AdminLoginDTO loginDTO) {
        // 查询管理员
        Admin admin = adminService.getByUsername(loginDTO.getUsername());
        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 校验密码
        if (!PasswordUtil.matches(loginDTO.getPassword(), admin.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查账号状态
        if (admin.getStatus() == null || admin.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());
        
        // 缓存 token 与管理员信息
        long expireSeconds = expiration / 1000;
        redisUtil.set(REDIS_ADMIN_TOKEN_PREFIX + token, admin.getId(), expireSeconds, TimeUnit.SECONDS);
        redisUtil.set(REDIS_ADMIN_PREFIX + admin.getId(), JSONObject.toJSONString(admin), expireSeconds, TimeUnit.SECONDS);
        

        
        // 构建响应
        AdminLoginResponseDTO response = new AdminLoginResponseDTO();
        response.setToken(token);
        response.setAdminInfo(adminService.convertToAdminInfoDTO(admin));
        
        return response;
    }
    
    @Override
    public void adminLogout(String token) {
        if (StringUtils.hasText(token)) {
            // 从 Redis 移除 token
            redisUtil.delete(REDIS_ADMIN_TOKEN_PREFIX + token);
            
            // 获取管理员 ID 并清理缓存
            Long adminId = jwtUtil.getUserIdFromToken(token);
            if (adminId != null) {
                redisUtil.delete(REDIS_ADMIN_PREFIX + adminId);
            }
        }
    }
    
    @Override
    public Long validateToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        
        // 校验 Token 格式
        if (!jwtUtil.validateToken(token)) {
            return null;
        }
        
        // 从 Redis 校验 token 是否存在
        Object userId = redisUtil.get(REDIS_TOKEN_PREFIX + token);
        if (userId == null) {
            return null;
        }
        
        // 刷新 token 过期时间
        long expireSeconds = expiration / 1000;
        redisUtil.expire(REDIS_TOKEN_PREFIX + token, expireSeconds, TimeUnit.SECONDS);
        
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        } else if (userId instanceof Long) {
            return (Long) userId;
        }
        
        return null;
    }
    
    @Override
    public Long validateAdminToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        
        // 校验 Token 格式
        if (!jwtUtil.validateToken(token)) {
            return null;
        }
        
        // 从 Redis 校验 token 是否存在
        Object adminId = redisUtil.get(REDIS_ADMIN_TOKEN_PREFIX + token);
        if (adminId == null) {
            return null;
        }
        
        // 刷新 token 过期时间
        long expireSeconds = expiration / 1000;
        redisUtil.expire(REDIS_ADMIN_TOKEN_PREFIX + token, expireSeconds, TimeUnit.SECONDS);
        
        if (adminId instanceof Integer) {
            return ((Integer) adminId).longValue();
        } else if (adminId instanceof Long) {
            return (Long) adminId;
        }
        
        return null;
    }
}





