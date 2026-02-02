package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.example.imrrp_back_end.dto.DoctorAdminDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户实体
 *
 * @author YMJ
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("tb_user")
public class User {
    
    /** 用户 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户名（4-20 个字符）
     */
    private String username;
    
    /**
     * 密码（加密存储）
     */
    private String password;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像 URL
     */
    private String avatar;
    
    /**
     * 联系方式（手机号）
     */
    private String contact;
    
    /**
     * 用户类型：patient-普通用户，doctor-医生
     */
    private String userType;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市名称
     */
    private String cityName;
    
    /**
     * 区县
     */
    private String district;
    
    /**
     * 省市区完整地址
     */
    private String region;
    
    /**
     * 医生资质图片 URL（仅医生用户）
     */
    private String certificateImage;
    
    /**
     * 资质审核状态：0-未提交，1-待审核，2-审核通过，3-审核失败
     */
    private Integer certificateStatus;
    
    /**
     * 账号状态：0-禁用，1-正常
     */
    private Integer status;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 最后登录 IP
     */
    private String lastLoginIp;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 删除时间（软删除）
     */
    @TableLogic
    private LocalDateTime deletedAt;


    public DoctorAdminDTO convertToDoctorAdminDTO(List<String> specialtyKeywords) {
        DoctorAdminDTO dto = new DoctorAdminDTO();
        BeanUtils.copyProperties(this, dto);
        dto.setSpecialtyKeywords(specialtyKeywords);
        return dto;
    }
}





