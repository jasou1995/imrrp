package com.example.imrrp_back_end.service;

import com.example.imrrp_back_end.dto.AdminLoginDTO;
import com.example.imrrp_back_end.dto.AdminLoginResponseDTO;
import com.example.imrrp_back_end.dto.LoginDTO;
import com.example.imrrp_back_end.dto.LoginResponseDTO;

/**
 * 认证服务接口（统一处理用户与管理员认证）
 *
 * @author YMJ
 */
public interface AuthService {
    
    /**
     * 用户登录
     *
     * @param loginDTO 登录参数
     * @return 登录响应 DTO
     */
    LoginResponseDTO login(LoginDTO loginDTO);
    
    /**
     * 管理员登录
     *
     * @param loginDTO 管理员登录参数
     * @return 管理员登录响应 DTO
     */
    AdminLoginResponseDTO adminLogin(AdminLoginDTO loginDTO);
    
    /**
     * 用户登出
     *
     * @param token Token
     */
    void logout(String token);
    
    /**
     * 管理员登出
     *
     * @param token Token
     */
    void adminLogout(String token);
    
    /**
     * 校验用户 Token
     *
     * @param token Token
     * @return 用户 ID；Token 无效则返回 null
     */
    Long validateToken(String token);
    
    /**
     * 校验管理员 Token
     *
     * @param token Token
     * @return 管理员 ID；Token 无效则返回 null
     */
    Long validateAdminToken(String token);
}





