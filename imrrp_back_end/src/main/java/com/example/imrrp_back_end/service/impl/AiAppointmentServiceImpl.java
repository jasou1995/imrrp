package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.imrrp_back_end.dto.DoctorSearchDTO;
import com.example.imrrp_back_end.entity.DoctorSpecialtyKeyword;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.service.AiAppointmentService;
import com.example.imrrp_back_end.service.ArkAiService;
import com.example.imrrp_back_end.service.DoctorSpecialtyKeywordService;
import com.example.imrrp_back_end.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 智能预约服务实现
 *
 * @author YMJ
 */
@Service
public class AiAppointmentServiceImpl implements AiAppointmentService {
    
    @Autowired
    private ArkAiService arkAiService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DoctorSpecialtyKeywordService doctorSpecialtyKeywordService;
    
    @Override
    public List<DoctorSearchDTO> recommendDoctors(Long userId, String description) {
        //调用 AI 提取关键词
        List<String> keywords;
        try {
            keywords = arkAiService.extractKeywordsFromText(description);
        } catch (Exception e) {
            throw new RuntimeException("AI关键词提取报错: " + e.getMessage());
        }
        
        if (CollectionUtils.isEmpty(keywords)) {
            return new ArrayList<>();
        }
        
        //获取当前用户信息（用于地理位置匹配）
        User currentUser = null;
        if (userId != null) {
            currentUser = userService.getById(userId);
        }
        
        //根据关键词查找匹配的医生
        Set<Long> matchedDoctorIds = findDoctorsByKeywords(keywords);
        
        if (CollectionUtils.isEmpty(matchedDoctorIds)) {
            return new ArrayList<>();
        }
        
        //获取匹配医生的完整信息
        List<User> doctors = userService.listByIds(matchedDoctorIds);
        
        //仅保留资质通过且状态正常的医生
        doctors = doctors.stream()
                .filter(d -> "doctor".equals(d.getUserType()))
                .filter(d -> d.getCertificateStatus() != null && d.getCertificateStatus() == 2)
                .filter(d -> d.getStatus() != null && d.getStatus() == 1)
                .collect(Collectors.toList());
        
        if (CollectionUtils.isEmpty(doctors)) {
            return new ArrayList<>();
        }
        
        //拉取医生的关键词
        List<Long> doctorIds = doctors.stream().map(User::getId).collect(Collectors.toList());
        Map<Long, List<String>> keywordsMap = doctorSpecialtyKeywordService.listKeywordsByDoctorIds(doctorIds);
        
        //计算每位医生的匹配度并排序
        List<DoctorMatchScore> matchScores = new ArrayList<>();
        for (User doctor : doctors) {
            // 计算关键词匹配度
            List<String> doctorKeywords = keywordsMap.getOrDefault(doctor.getId(), new ArrayList<>());
            int keywordMatchCount = calculateKeywordMatchCount(keywords, doctorKeywords);
            
            // 计算地理位置匹配得分
            int locationScore = calculateLocationScore(currentUser, doctor);
            
            // 综合匹配度 = 关键词匹配数 * 100 + 地理位置得分
            int totalScore = keywordMatchCount * 100 + locationScore;
            
            matchScores.add(new DoctorMatchScore(doctor, doctorKeywords, totalScore));
        }
        
        //匹配度排序，取前 3 名
        matchScores.sort((a, b) -> Integer.compare(b.totalScore, a.totalScore));
        List<DoctorMatchScore> topMatches = matchScores.stream()
                .limit(3)
                .collect(Collectors.toList());
        
        //转换为 DTO
        List<DoctorSearchDTO> result = new ArrayList<>();
        for (DoctorMatchScore match : topMatches) {
            DoctorSearchDTO dto = new DoctorSearchDTO();
            dto.setId(match.doctor.getId());
            dto.setNickname(match.doctor.getNickname());
            dto.setAvatar(match.doctor.getAvatar());
            dto.setProvince(match.doctor.getProvince());
            dto.setCityName(match.doctor.getCityName());
            dto.setDistrict(match.doctor.getDistrict());
            dto.setRegion(match.doctor.getRegion());
            dto.setCertificateStatus(match.doctor.getCertificateStatus());
            dto.setSpecialtyKeywords(match.keywords);
            result.add(dto);
        }
        
        return result;
    }
    
    /** 根据关键词查找医生 ID */
    private Set<Long> findDoctorsByKeywords(List<String> keywords) {
        Set<Long> doctorIds = new HashSet<>();
        
        for (String keyword : keywords) {
            if (!StringUtils.hasText(keyword)) {
                continue;
            }
            
            LambdaQueryWrapper<DoctorSpecialtyKeyword> wrapper = new LambdaQueryWrapper<>();
            // 模糊匹配，支持部分匹配
            wrapper.like(DoctorSpecialtyKeyword::getKeyword, keyword.trim());
            List<DoctorSpecialtyKeyword> matched = doctorSpecialtyKeywordService.list(wrapper);
            
            if (!CollectionUtils.isEmpty(matched)) {
                for (DoctorSpecialtyKeyword dsk : matched) {
                    doctorIds.add(dsk.getDoctorId());
                }
            }
        }
        
        return doctorIds;
    }
    
    /** 计算关键词匹配数量 */
    private int calculateKeywordMatchCount(List<String> userKeywords, List<String> doctorKeywords) {
        if (CollectionUtils.isEmpty(userKeywords) || CollectionUtils.isEmpty(doctorKeywords)) {
            return 0;
        }
        
        int matchCount = 0;
        for (String userKeyword : userKeywords) {
            for (String doctorKeyword : doctorKeywords) {
                // 支持包含匹配（不区分大小写）
                if (doctorKeyword.toLowerCase().contains(userKeyword.toLowerCase()) ||
                    userKeyword.toLowerCase().contains(doctorKeyword.toLowerCase())) {
                    matchCount++;
                    break; // 每个用户关键词只计一次
                }
            }
        }
        
        return matchCount;
    }
    
    /**
     * 计算地理位置匹配得分
     * 同区县：30 分，同行政市：20 分，同省：10 分，不同省份：0 分
     */
    private int calculateLocationScore(User currentUser, User doctor) {
        if (currentUser == null) {
            return 0;
        }
        
        // 同区县
        if (StringUtils.hasText(currentUser.getDistrict()) && 
            StringUtils.hasText(doctor.getDistrict()) &&
            currentUser.getDistrict().equals(doctor.getDistrict())) {
            return 30;
        }
        
        // 同城市
        if (StringUtils.hasText(currentUser.getCityName()) && 
            StringUtils.hasText(doctor.getCityName()) &&
            currentUser.getCityName().equals(doctor.getCityName())) {
            return 20;
        }
        
        // 同省份
        if (StringUtils.hasText(currentUser.getProvince()) && 
            StringUtils.hasText(doctor.getProvince()) &&
            currentUser.getProvince().equals(doctor.getProvince())) {
            return 10;
        }
        
        return 0;
    }
    
    /** 医生匹配得分内部类 */
    private static class DoctorMatchScore {
        User doctor;
        List<String> keywords;
        int totalScore;
        
        DoctorMatchScore(User doctor, List<String> keywords, int totalScore) {
            this.doctor = doctor;
            this.keywords = keywords;
            this.totalScore = totalScore;
        }
    }
}


