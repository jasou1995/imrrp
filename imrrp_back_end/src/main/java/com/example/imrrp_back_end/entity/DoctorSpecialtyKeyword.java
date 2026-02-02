package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医生擅长领域关键词
 */
@Data
@TableName("tb_doctor_specialty_keyword")
public class DoctorSpecialtyKeyword {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 医生用户ID
     */
    private Long doctorId;
    
    /**
     * 关键词
     */
    private String keyword;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}


