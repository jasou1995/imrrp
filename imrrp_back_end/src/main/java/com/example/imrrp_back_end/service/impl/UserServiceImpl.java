package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.common.ResultCode;
import com.example.imrrp_back_end.dto.*;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.mapper.UserMapper;
import com.example.imrrp_back_end.service.DoctorSpecialtyKeywordService;
import com.example.imrrp_back_end.service.UserService;
import com.example.imrrp_back_end.util.PasswordUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 *
 * @author YMJ
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private DoctorSpecialtyKeywordService doctorSpecialtyKeywordService;
    
    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }
    
    @Override
    public User getByContact(String contact) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getContact, contact);
        return this.getOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoDTO register(RegisterDTO registerDTO) {
        // 校验两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }
        
        // 检查用户名是否已存在
        if (getByUsername(registerDTO.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (getByContact(registerDTO.getContact()) != null) {
            throw new RuntimeException("手机号已被注册");
        }
        
        // 医生用户需要上传资质证书
        if ("doctor".equals(registerDTO.getUserType()) &&
            !StringUtils.hasText(registerDTO.getCertificateImage())) {
            throw new RuntimeException("医生用户必须上传资质证明");
        }
        
        // 创建用户实体
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setNickname(StringUtils.hasText(registerDTO.getNickname()) ? registerDTO.getNickname().trim() : null);
        user.setPassword(PasswordUtil.encode(registerDTO.getPassword()));
        user.setContact(registerDTO.getContact());
        user.setUserType(registerDTO.getUserType());
        user.setProvince(registerDTO.getProvince());
        user.setCityName(registerDTO.getCityName());
        user.setDistrict(registerDTO.getDistrict());
        user.setRegion(registerDTO.getRegion());
        user.setCertificateImage(registerDTO.getCertificateImage());
        // 医生用户默认需要审核
        user.setCertificateStatus("doctor".equals(registerDTO.getUserType()) ? 1 : 0);
        // 默认启用
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        


        this.save(user);
        
        // 医生用户：保存专长关键词
        if ("doctor".equals(registerDTO.getUserType())) {
            List<String> kws = registerDTO.getSpecialtyKeywords();
            if (kws != null && !kws.isEmpty()) {
                doctorSpecialtyKeywordService.saveKeywordsForDoctor(user.getId(), kws);
            }
        }
        
        return convertToUserInfoDTO(user);
    }
    
    @Override
    public UserInfoDTO convertToUserInfoDTO(User user) {
        if (user == null) {
            return null;
        }
        
        UserInfoDTO dto = new UserInfoDTO();
        BeanUtils.copyProperties(user, dto);
        
        // 手机号脱敏处理
        if (StringUtils.hasText(user.getContact())) {
            String contact = user.getContact();
            if (contact.length() == 11) {
                dto.setContact(contact.substring(0, 3) + "****" + contact.substring(7));
            }
        }
        
        return dto;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLastLoginInfo(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);
    }

    @Override
    public PageResult<DoctorAdminDTO> listDoctors(Integer page, Integer size, String keyword, Integer certificateStatus) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, "doctor");

        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(User::getUsername, kw)
                    .or().like(User::getNickname, kw)
                    .or().like(User::getContact, kw));
        }

        if (certificateStatus != null) {
            wrapper.eq(User::getCertificateStatus, certificateStatus);
        }

        wrapper.orderByDesc(User::getCreatedAt);

        Page<User> resultPage = page(pageParam, wrapper);
        List<User> records = resultPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return PageResult.empty(resultPage.getCurrent(), resultPage.getSize());
        }

        List<Long> doctorIds = records.stream()
                .map(User::getId)
                .collect(Collectors.toList());

        Map<Long, List<String>> keywordMap = doctorSpecialtyKeywordService.listKeywordsByDoctorIds(doctorIds);

        List<DoctorAdminDTO> dtoList = records.stream()
                .map(user -> user.convertToDoctorAdminDTO(keywordMap.getOrDefault(user.getId(), Collections.emptyList())))
                .collect(Collectors.toList());

        PageResult<DoctorAdminDTO> pageResult = new PageResult<>(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                dtoList
        );

        return pageResult;
    }

    @Override
    public Result<DoctorAdminDTO> auditDoctorCertificate(Long id, DoctorCertificateAuditRequest request) {
        User user = getById(id);
        if (user == null || !"doctor".equals(user.getUserType())) {
            return Result.fail(ResultCode.NOT_FOUND);
        }

        Integer status = request.getStatus();
        if (status < 0 || status > 3) {
            return Result.fail(ResultCode.PARAM_ERROR.getCode(), "审核状态不合法");
        }

        User update = new User();
        update.setId(id);
        update.setCertificateStatus(status);
        updateById(update);

        User updated = getById(id);
        List<String> keywords = doctorSpecialtyKeywordService.listKeywordsByDoctorIds(Collections.singleton(id))
                .getOrDefault(id, Collections.emptyList());

        return Result.success("审核完成", updated.convertToDoctorAdminDTO(keywords));
    }



}





