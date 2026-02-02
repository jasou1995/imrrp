package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.dto.AdminInfoDTO;
import com.example.imrrp_back_end.entity.Admin;
import com.example.imrrp_back_end.mapper.AdminMapper;
import com.example.imrrp_back_end.service.AdminService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 管理员服务实现类
 * 
 * @author YMJ
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {
    
    @Override
    public Admin getByUsername(String username) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, username);
        return this.getOne(wrapper);
    }
    
    @Override
    public AdminInfoDTO convertToAdminInfoDTO(Admin admin) {
        if (admin == null) {
            return null;
        }
        
        AdminInfoDTO dto = new AdminInfoDTO();
        BeanUtils.copyProperties(admin, dto);
        
        return dto;
    }
    

}


