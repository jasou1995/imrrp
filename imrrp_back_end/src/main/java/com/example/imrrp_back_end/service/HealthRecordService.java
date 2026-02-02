package com.example.imrrp_back_end.service;

import com.example.imrrp_back_end.dto.HealthRecordDTO;
import com.example.imrrp_back_end.dto.RecognizeMedicalDTO;
import com.example.imrrp_back_end.dto.RecognizeReportDTO;

import java.util.List;

/**
 * 健康记录服务接口
 *
 * @author YMJ
 */
public interface HealthRecordService {
    
    /**
     * 获取用户的健康记录列表
     *
     * @param userId   用户 ID
     * @param category 分类：report（检查报告）、medical（病历）、allergy（过敏史）、medicine（用药记录）
     * @return 健康记录列表
     */
    List<HealthRecordDTO> getRecords(Long userId, String category);
    
    /**
     * 创建健康记录
     *
     * @param userId    用户 ID
     * @param recordDTO 健康记录 DTO
     * @return 新建后的健康记录 DTO
     */
    HealthRecordDTO createRecord(Long userId, HealthRecordDTO recordDTO);
    
    /**
     * 更新健康记录
     *
     * @param userId    用户 ID
     * @param recordId  记录 ID
     * @param recordDTO 健康记录 DTO
     * @return 更新后的健康记录 DTO
     */
    HealthRecordDTO updateRecord(Long userId, Long recordId, HealthRecordDTO recordDTO);
    
    /**
     * 删除健康记录
     *
     * @param userId   用户 ID
     * @param recordId 记录 ID
     */
    void deleteRecord(Long userId, Long recordId);
    
    /**
     * 识别检查报告图片
     *
     * @param reportImage 检查报告图片文件
     * @return 识别结果（包含报告名称和检查时间）
     */
    RecognizeReportDTO recognizeReport(org.springframework.web.multipart.MultipartFile reportImage);
    
    /**
     * 识别病历图片
     *
     * @param medicalImage 病历图片文件
     * @return 识别结果（包含时间、关键词列表及图片 URL）
     */
    RecognizeMedicalDTO recognizeMedicalRecord(org.springframework.web.multipart.MultipartFile medicalImage);
}


