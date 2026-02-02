package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康记录实体
 *
 * @author YMJ
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("tb_health_record")
public class HealthRecord {
    
    /** 记录 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户 ID
     */
    private Long userId;
    
    /**
     * 分类：report-检查报告；medical-病历；allergy-过敏史；medicine-用药记录
     */
    private String category;
    
    /**
     * 记录名称（如报告名、病历名等）
     */
    private String name;
    
    /**
     * 图片 URL（检查报告、病历等）
     */
    private String imageUrl;
    
    /**
     * 检查时间（检查报告使用）
     */
    private LocalDate checkTime;
    
    /**
     * 关键词 JSON 数组（病历使用）
     */
    private String keywords;
    
    /**
     * 过敏源名称（过敏史使用）
     */
    private String allergyName;
    
    /**
     * 药品名称（用药记录使用）
     */
    private String medicineName;
    
    /**
     * 用药时间（用药记录使用）
     */
    private LocalDateTime medicineTime;
    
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


