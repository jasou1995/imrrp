package com.example.imrrp_back_end.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 注册请求 DTO
 * 
 * @author YMJ
 */
@Data
public class RegisterDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度需在 4-20 个字符之间")
    private String username;
    
    /**
     * 昵称/真实姓名
     */
    @NotBlank(message = "昵称或真实姓名不能为空")
    @Size(max = 50, message = "昵称或真实姓名长度不能超过 50 个字符")
    private String nickname;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度不能少于 6 位")
    private String password;
    
    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 联系方式（手机号）
     */
    @NotBlank(message = "联系方式不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String contact;
    
    /**
     * 用户类型：patient-普通用户，doctor-医生
     */
    @NotBlank(message = "用户类型不能为空")
    @Pattern(regexp = "^(patient|doctor)$", message = "用户类型只能是 patient 或 doctor")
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
     * 医生资质图片 URL（仅医生必填）
     */
    private String certificateImage;
    
    /**
     * 医生专长关键词（仅医生用户，选填）
     */
    private List<String> specialtyKeywords;
}





