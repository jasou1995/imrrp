package com.example.imrrp_back_end.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康记录 DTO
 *
 * @author YMJ
 */
@Data
public class HealthRecordDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 记录 ID */
    private Long id;
    
    /**
     * 分类：report、medical、allergy、medicine
     */
    @NotBlank(message = "分类不能为空")
    @Pattern(regexp = "^(report|medical|allergy|medicine)$", message = "分类只能是 report/medical/allergy/medicine")
    private String category;
    
    /**
     * 记录名称（报告名、病历名等）
     */
    private String name;
    
    /**
     * 图片 URL（检查报告、病历等）
     */
    private String imageUrl;
    
    /**
     * 检查时间（检查报告）
     */
    private LocalDate checkTime;
    
    /**
     * 关键词列表（病历）
     */
    private List<String> keywords;
    
    /**
     * 过敏源名称（过敏史）
     */
    private String allergyName;
    
    /**
     * 药品名称（用药记录）
    */
    private String medicineName;
    
    /**
     * 用药时间（用药记录）
     */
    private LocalDateTime medicineTime;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /**
     * 上传时间（前端展示用）
     */
    private LocalDateTime uploadTime;
}


