package com.example.imrrp_back_end.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 医生回复预约 DTO
 *
 * @author YMJ
 */
@Data
public class AppointmentResponseDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 是否接受预约：true-接受（变更为待就诊），false-拒绝（变更为已取消）
     */
    @NotNull(message = "请确认是否接受预约")
    private Boolean accept;
    
    /**
     * 医生回复备注
     */
    private String response;
}


