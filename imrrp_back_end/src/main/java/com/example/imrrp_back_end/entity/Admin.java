package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 管理员实体
 *
 * @author YMJ
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("tb_admin")
public class Admin {
    
    /** 管理员 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 管理员用户名
     */
    private String username;
    
    /**
     * 密码（加密存储）
     */
    private String password;
    
    /**
     * 管理员昵称
     */
    private String nickname;
    
    /**
     * 头像 URL
     */
    private String avatar;
    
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
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 删除时间（软删除）
     */
    @TableLogic
    private LocalDateTime deletedAt;
}


