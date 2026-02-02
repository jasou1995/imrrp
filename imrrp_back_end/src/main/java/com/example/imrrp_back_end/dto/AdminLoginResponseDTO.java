package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 管理员登录响应 DTO
 *
 * 封装管理员登录成功后返回的 Token 和管理员基本信息。
 *
 * @author YMJ
 */
@Data
public class AdminLoginResponseDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 认证 Token
     */
    private String token;
    
    /**
     * 管理员信息
     */
    private AdminInfoDTO adminInfo;
}


