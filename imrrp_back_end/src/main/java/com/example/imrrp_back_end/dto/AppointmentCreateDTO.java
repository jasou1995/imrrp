package com.example.imrrp_back_end.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 创建预约 DTO
 *
 * @author YMJ
 */
@Data
public class AppointmentCreateDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 医生 ID */
    @NotNull(message = "医生 ID 不能为空")
    private Long doctorId;
    
    /**
     * 预约时间
     */
    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointmentTime;
    
    /**
     * 症状描述（AI 预约将自动填写）
     */
    private String symptomDescription;
    
    /**
     * 备注信息
     */
    private String remark;
}


