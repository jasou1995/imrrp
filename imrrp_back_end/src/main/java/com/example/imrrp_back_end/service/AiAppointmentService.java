package com.example.imrrp_back_end.service;

import com.example.imrrp_back_end.dto.DoctorSearchDTO;

import java.util.List;

/**
 * AI 智能预约服务接口
 *
 * @author YMJ
 */
public interface AiAppointmentService {
    
    /**
     * 根据用户病情描述智能推荐医生
     *
     * @param userId      当前用户 ID（用于定位）
     * @param description 症状或需求描述
     * @return 推荐的医生列表（最多 5 个，按匹配度排序）
     */
    List<DoctorSearchDTO> recommendDoctors(Long userId, String description);
}


