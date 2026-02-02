package com.example.imrrp_back_end.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 医生在聊天中可查看的患者上下文信息
 */
@Data
public class PatientContextDTO implements Serializable {

    private Long patientId;

    private String patientName;

    private String patientAvatar;

    private String contact;

    private String region;

    /**
     * 健康记录分类映射
     */
    private Map<String, List<HealthRecordDTO>> records;
}

