package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.dto.DoctorSearchDTO;
import com.example.imrrp_back_end.entity.DoctorSpecialtyKeyword;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.mapper.UserMapper;
import com.example.imrrp_back_end.service.DoctorService;
import com.example.imrrp_back_end.service.DoctorSpecialtyKeywordService;
import com.example.imrrp_back_end.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 医生服务实现类
 *
 * @author YMJ
 */
@Service
public class DoctorServiceImpl extends ServiceImpl<UserMapper, User> implements DoctorService {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DoctorSpecialtyKeywordService doctorSpecialtyKeywordService;
    
    @Override
    public List<DoctorSearchDTO> searchDoctors(Long userId, String scope, String keyword, Integer page, Integer size) {
        // 获取当前用户信息
        User currentUser = null;
        if (userId != null) {
            currentUser = userService.getById(userId);
        }
        
        // 构建查询条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询医生用户
        wrapper.eq(User::getUserType, "doctor");
        
        // 只查询已认证且状态正常的医生
        wrapper.eq(User::getCertificateStatus, 2);
        wrapper.eq(User::getStatus, 1);
        
        // 根据范围筛选
        if (currentUser != null && StringUtils.hasText(scope) && !"all".equals(scope)) {
            if ("district".equals(scope) && StringUtils.hasText(currentUser.getDistrict())) {
                wrapper.eq(User::getDistrict, currentUser.getDistrict());
            } else if ("city".equals(scope) && StringUtils.hasText(currentUser.getCityName())) {
                wrapper.eq(User::getCityName, currentUser.getCityName());
            } else if ("province".equals(scope) && StringUtils.hasText(currentUser.getProvince())) {
                wrapper.eq(User::getProvince, currentUser.getProvince());
            }
        }
        
        // 若存在关键词，优先通过关键词筛选医生 ID
        Set<Long> doctorIdsByKeyword = null;
        // 处理 keyword 为 null、"undefined" 字符串或空字符串的情况
        if (keyword != null && !"undefined".equalsIgnoreCase(keyword)) {
            String trimmedKeyword = keyword.trim();
            if (StringUtils.hasText(trimmedKeyword)) {
                // 查询包含该关键词的医生 ID
                LambdaQueryWrapper<DoctorSpecialtyKeyword> keywordWrapper = new LambdaQueryWrapper<>();
                keywordWrapper.like(DoctorSpecialtyKeyword::getKeyword, trimmedKeyword);
                List<DoctorSpecialtyKeyword> keywords = doctorSpecialtyKeywordService.list(keywordWrapper);
                
                if (!CollectionUtils.isEmpty(keywords)) {
                    doctorIdsByKeyword = keywords.stream()
                            .map(DoctorSpecialtyKeyword::getDoctorId)
                            .collect(Collectors.toSet());
                } else {
                    // 如果没有匹配到关键词，返回空列表
                    return new ArrayList<>();
                }
            }
        }
        
        // 如果有关键词筛选条件，追加医生 ID 条件
        if (doctorIdsByKeyword != null && !doctorIdsByKeyword.isEmpty()) {
            wrapper.in(User::getId, doctorIdsByKeyword);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(User::getCreatedAt);
        
        // 分页查询
        Page<User> pageParam = new Page<>(page != null && page > 0 ? page : 1, size != null && size > 0 ? size : 10);
        Page<User> doctorPage = this.page(pageParam, wrapper);
        
        List<User> doctors = doctorPage.getRecords();
        if (CollectionUtils.isEmpty(doctors)) {
            return new ArrayList<>();
        }
        
        // 获取所有医生的关键词
        List<Long> doctorIds = doctors.stream().map(User::getId).collect(Collectors.toList());
        Map<Long, List<String>> keywordsMap = doctorSpecialtyKeywordService.listKeywordsByDoctorIds(doctorIds);
        
        // 转换为 DTO
        List<DoctorSearchDTO> result = new ArrayList<>();
        for (User doctor : doctors) {
            DoctorSearchDTO dto = new DoctorSearchDTO();
            dto.setId(doctor.getId());
            dto.setNickname(doctor.getNickname());
            dto.setAvatar(doctor.getAvatar());
            dto.setProvince(doctor.getProvince());
            dto.setCityName(doctor.getCityName());
            dto.setDistrict(doctor.getDistrict());
            dto.setRegion(doctor.getRegion());
            dto.setCertificateStatus(doctor.getCertificateStatus());
            dto.setSpecialtyKeywords(keywordsMap.getOrDefault(doctor.getId(), new ArrayList<>()));
            result.add(dto);
        }
        
        return result;
    }
    
    @Override
    public Long countDoctors(Long userId, String scope, String keyword) {
        // 获取当前用户信息
        User currentUser = null;
        if (userId != null) {
            currentUser = userService.getById(userId);
        }
        
        // 构建查询条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, "doctor");
        wrapper.eq(User::getCertificateStatus, 2);
        wrapper.eq(User::getStatus, 1);
        
        // 根据范围筛选
        if (currentUser != null && StringUtils.hasText(scope) && !"all".equals(scope)) {
            if ("district".equals(scope) && StringUtils.hasText(currentUser.getDistrict())) {
                wrapper.eq(User::getDistrict, currentUser.getDistrict());
            } else if ("city".equals(scope) && StringUtils.hasText(currentUser.getCityName())) {
                wrapper.eq(User::getCityName, currentUser.getCityName());
            } else if ("province".equals(scope) && StringUtils.hasText(currentUser.getProvince())) {
                wrapper.eq(User::getProvince, currentUser.getProvince());
            }
        }
        
        // 关键字筛选
        // 处理 keyword 为 null、"undefined" 字符串或空字符串的情况
        if (keyword != null && !"undefined".equalsIgnoreCase(keyword)) {
            String trimmedKeyword = keyword.trim();
            if (StringUtils.hasText(trimmedKeyword)) {
                LambdaQueryWrapper<DoctorSpecialtyKeyword> keywordWrapper = new LambdaQueryWrapper<>();
                keywordWrapper.like(DoctorSpecialtyKeyword::getKeyword, trimmedKeyword);
                List<DoctorSpecialtyKeyword> keywords = doctorSpecialtyKeywordService.list(keywordWrapper);
                
                if (!CollectionUtils.isEmpty(keywords)) {
                    Set<Long> doctorIds = keywords.stream()
                            .map(DoctorSpecialtyKeyword::getDoctorId)
                            .collect(Collectors.toSet());
                    wrapper.in(User::getId, doctorIds);
                } else {
                    return 0L;
                }
            }
        }
        
        return this.count(wrapper);
    }
}


