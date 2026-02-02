package com.example.imrrp_back_end.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约 DTO
 *
 * @author YMJ
 */
@Data
public class AppointmentDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 预约 ID
     */
    private Long id;
    
    /**
     * 患者用户 ID
     */
    private Long patientId;
    
    /**
     * 患者昵称
     */
    private String patientName;
    
    /**
     * 患者头像
     */
    private String patientAvatar;
    
    /**
     * 医生用户 ID
     */
    private Long doctorId;
    
    /**
     * 医生姓名
     */
    private String doctorName;
    
    /**
     * 医生头像
     */
    private String doctorAvatar;
    
    /**
     * 预约时间
     */
    private LocalDateTime appointmentTime;
    
    /**
     * 症状描述
     */
    private String symptomDescription;
    
    /**
     * 备注信息
     */
    private String remark;
    
    /**
     * 预约状态：booked-已预约，pending-待就诊，completed-已完成，cancelled-已取消
     */
    private String status;
    
    /**
     * 医生回复
     */
    private String doctorResponse;
    
    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
    
    /**
     * 取消时间
     */
    private LocalDateTime cancelledAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}


