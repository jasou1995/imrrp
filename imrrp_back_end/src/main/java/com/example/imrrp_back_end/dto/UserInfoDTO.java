package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息 DTO（返回给前端，不包含敏感字段）
 *
 * @author YMJ
 */
@Data
public class UserInfoDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 用户 ID */
    private Long id;
    
    /** 用户名 */
    private String username;
    
    /** 昵称 */
    private String nickname;
    
    /** 头像 URL */
    private String avatar;
    
    /**
     * 联系方式（手机号，已脱敏）
     */
    private String contact;
    
    /**
     * 用户类型：patient-普通用户，doctor-医生
     */
    private String userType;
    
    /** 省份 */
    private String province;
    
    /** 城市名称 */
    private String cityName;
    
    /** 区县 */
    private String district;
    
    /** 省市区完整地址 */
    private String region;
    
    /**
     * 资质审核状态：0-未提交，1-待审核，2-已通过，3-审核失败
     */
    private Integer certificateStatus;
    
    /**
     * 账号状态：0-禁用，1-正常
     */
    private Integer status;
    
    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;
    
    /** 创建时间 */
    private LocalDateTime createdAt;
}





