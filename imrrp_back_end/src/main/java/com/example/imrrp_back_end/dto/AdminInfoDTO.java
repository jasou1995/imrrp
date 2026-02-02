package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理员信息 DTO（返回前端，不含敏感字段）
 *
 * @author YMJ
 */
@Data
public class AdminInfoDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 管理员 ID */
    private Long id;
    
    /** 用户名 */
    private String username;
    
    /** 昵称 */
    private String nickname;
    
    /** 头像 URL */
    private String avatar;
    
    /**
     * 账号状态：0-禁用，1-正常
     */
    private Integer status;
    
    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;
    
    /** 创建时间 */
    private LocalDateTime createdAt;
}


