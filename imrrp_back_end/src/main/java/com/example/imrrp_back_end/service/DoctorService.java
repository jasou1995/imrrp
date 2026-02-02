package com.example.imrrp_back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.imrrp_back_end.dto.DoctorSearchDTO;
import com.example.imrrp_back_end.entity.User;

import java.util.List;

/**
 * 医生服务接口
 *
 * @author YMJ
 */
public interface DoctorService extends IService<User> {
    
    /**
     * 搜索医生列表
     *
     * @param userId  当前用户 ID（用于获取地区信息）
     * @param scope   区域范围：district/city/province/all
     * @param keyword 关键词（匹配医生关键词或专长）
     * @param page    页码（从 1 开始）
     * @param size    每页数量
     * @return 医生列表
     */
    List<DoctorSearchDTO> searchDoctors(Long userId, String scope, String keyword, Integer page, Integer size);
    
    /**
     * 获取医生总数（用于分页）
     *
     * @param userId  当前用户 ID
     * @param scope   范围
     * @param keyword 关键词
     * @return 医生总数
     */
    Long countDoctors(Long userId, String scope, String keyword);
}


