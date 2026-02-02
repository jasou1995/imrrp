package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应 DTO
 *
 * @author YMJ
 */
@Data
public class LoginResponseDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Token
     */
    private String token;
    
    /**
     * 用户信息
     */
    private UserInfoDTO userInfo;
}





