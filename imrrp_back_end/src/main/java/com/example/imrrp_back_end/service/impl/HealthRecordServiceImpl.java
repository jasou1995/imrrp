package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.dto.HealthRecordDTO;
import com.example.imrrp_back_end.dto.RecognizeMedicalDTO;
import com.example.imrrp_back_end.dto.RecognizeReportDTO;
import com.example.imrrp_back_end.entity.HealthRecord;
import com.example.imrrp_back_end.mapper.HealthRecordMapper;
import com.example.imrrp_back_end.service.ArkAiService;
import com.example.imrrp_back_end.service.FileService;
import com.example.imrrp_back_end.service.HealthRecordService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.java.Log;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 健康记录服务实现类
 *
 * @author YMJ
 */
@Service
@Log
public class HealthRecordServiceImpl extends ServiceImpl<HealthRecordMapper, HealthRecord> implements HealthRecordService {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Autowired
    private ArkAiService arkAiService;
    
    @Autowired
    private FileService fileService;
    
    @Override
    public List<HealthRecordDTO> getRecords(Long userId, String category) {
        LambdaQueryWrapper<HealthRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthRecord::getUserId, userId)
               .eq(HealthRecord::getCategory, category)
               .orderByDesc(HealthRecord::getCreatedAt);
        
        List<HealthRecord> records = this.list(wrapper);
        return convertToDTOList(records);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HealthRecordDTO createRecord(Long userId, HealthRecordDTO recordDTO) {
        HealthRecord record = new HealthRecord();
        record.setUserId(userId);
        record.setCategory(recordDTO.getCategory());
        record.setName(recordDTO.getName());
        record.setImageUrl(recordDTO.getImageUrl());
        record.setCheckTime(recordDTO.getCheckTime());
        
        // 处理关键字（病历）
        if (recordDTO.getKeywords() != null && !recordDTO.getKeywords().isEmpty()) {
            try {
                record.setKeywords(objectMapper.writeValueAsString(recordDTO.getKeywords()));
            } catch (Exception e) {
                throw new RuntimeException("关键字序列化失败", e);
            }
        }
        
        record.setAllergyName(recordDTO.getAllergyName());
        record.setMedicineName(recordDTO.getMedicineName());
        record.setMedicineTime(recordDTO.getMedicineTime());
        
        this.save(record);
        return convertToDTO(record);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HealthRecordDTO updateRecord(Long userId, Long recordId, HealthRecordDTO recordDTO) {
        HealthRecord record = this.getById(recordId);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改该记录");
        }
        
        // 鏇存柊瀛楁
        if (StringUtils.hasText(recordDTO.getName())) {
            record.setName(recordDTO.getName());
        }
        if (StringUtils.hasText(recordDTO.getImageUrl())) {
            record.setImageUrl(recordDTO.getImageUrl());
        }
        if (recordDTO.getCheckTime() != null) {
            record.setCheckTime(recordDTO.getCheckTime());
        }
        
        // 处理关键字（病历）
        if (recordDTO.getKeywords() != null) {
            try {
                record.setKeywords(objectMapper.writeValueAsString(recordDTO.getKeywords()));
            } catch (Exception e) {
                throw new RuntimeException("关键字序列化失败", e);
            }
        }
        
        if (StringUtils.hasText(recordDTO.getAllergyName())) {
            record.setAllergyName(recordDTO.getAllergyName());
        }
        if (StringUtils.hasText(recordDTO.getMedicineName())) {
            record.setMedicineName(recordDTO.getMedicineName());
        }
        if (recordDTO.getMedicineTime() != null) {
            record.setMedicineTime(recordDTO.getMedicineTime());
        }
        
        this.updateById(record);
        return convertToDTO(record);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long userId, Long recordId) {
        HealthRecord record = this.getById(recordId);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除该记录");
        }
        
        this.removeById(recordId);
    }
    
    @Override
    public RecognizeReportDTO recognizeReport(MultipartFile reportImage) {
        try {
            // 调用 ArkAiService 识别检查报告
            Map<String, String> recognitionResult = arkAiService.recognizeReportImage(reportImage);
            
            // 识别成功后上传图片获取 URL
            String imageUrl = fileService.uploadImage(reportImage, "health");
            
            RecognizeReportDTO result = new RecognizeReportDTO();
            
            // 设置图片 URL
            result.setImageUrl(imageUrl);
            
            // 设置主题（报告名称）
            String theme = recognitionResult.get("主题");
            if (StringUtils.hasText(theme) && !theme.equals("无明确主题信息")) {
                result.setName(theme);
            } else {
                result.setName("无明确主题信息");
            }
            
            // 解析检查时间
            String checkTimeStr = recognitionResult.get("检查时间");
            if (StringUtils.hasText(checkTimeStr) && !checkTimeStr.equals("无明确时间信息")) {
                try {
                    // 解析格式如 2024/11/15
                    String[] parts = checkTimeStr.split("/|-");
                    if (parts.length == 3) {
                        int year = Integer.parseInt(parts[0].trim());
                        int month = Integer.parseInt(parts[1].trim());
                        int day = Integer.parseInt(parts[2].trim());
                        result.setCheckTime(LocalDate.of(year, month, day));
                    } else {
                        // 其他格式直接置空
                        result.setCheckTime(null);
                    }
                } catch (Exception e) {
                    // 解析失败置空
                    result.setCheckTime(null);
                }
            } else {
                result.setCheckTime(null);
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("识别检查报告失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public RecognizeMedicalDTO recognizeMedicalRecord(MultipartFile medicalImage) {
        try {
            log.info("【病历识别】开始：" + LocalDateTime.now());
            // 调用 ArkAiService 识别病历
            Map<String, Object> recognitionResult = arkAiService.recognizeMedicalRecordImage(medicalImage);
            log.info("【病历识别】结束：" + LocalDateTime.now());
            
            // 识别成功后上传图片获取 URL
            String imageUrl = fileService.uploadImage(medicalImage, "health");
            
            RecognizeMedicalDTO result = new RecognizeMedicalDTO();
            
            // 设置图片 URL
            result.setImageUrl(imageUrl);
            
            // 设置时间
            Object timeObj = recognitionResult.get("time");
            if (timeObj instanceof LocalDate) {
                result.setTime((LocalDate) timeObj);
            } else {
                result.setTime(null);
            }
            
            // 设置关键词列表
            Object keywordsObj = recognitionResult.get("keywords");
            if (keywordsObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> keywords = (List<String>) keywordsObj;
                result.setKeywords(keywords);
            } else {
                result.setKeywords(new ArrayList<>());
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("识别病历失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 转换为 DTO
     */
    private HealthRecordDTO convertToDTO(HealthRecord record) {
        if (record == null) {
            return null;
        }
        
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(record, dto);
        
        // 处理关键字（病历）
        if (StringUtils.hasText(record.getKeywords())) {
            try {
                List<String> keywords = objectMapper.readValue(record.getKeywords(), new TypeReference<List<String>>() {});
                dto.setKeywords(keywords);
            } catch (Exception e) {
                dto.setKeywords(new ArrayList<>());
            }
        }
        
        // 兼容前端字段
        dto.setCreateTime(record.getCreatedAt());
        dto.setUploadTime(record.getCreatedAt());
        
        return dto;
    }
    
    /**
     * 杞崲涓篋TO鍒楄〃
     */
    private List<HealthRecordDTO> convertToDTOList(List<HealthRecord> records) {
        List<HealthRecordDTO> dtoList = new ArrayList<>();
        for (HealthRecord record : records) {
            dtoList.add(convertToDTO(record));
        }
        return dtoList;
    }
}


