package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 预约实体
 *
 * @author YMJ
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("tb_appointment")
public class Appointment {
    
    /** 预约 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 患者 ID
     */
    private Long patientId;
    
    /**
     * 医生 ID
     */
    private Long doctorId;
    
    /**
     * 预约时间
     */
    private LocalDateTime appointmentTime;
    
    /**
     * 症状描述（AI 预约会自动填写）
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
     * 医生回复（接受或拒绝时填写）
     */
    private String doctorResponse;
    
    /**
     * 完成时间（患者确认或自动完成）
     */
    private LocalDateTime completedAt;
    
    /**
     * 取消时间
     */
    private LocalDateTime cancelledAt;
    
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


