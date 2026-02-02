package com.example.imrrp_back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.imrrp_back_end.dto.AdminInfoDTO;
import com.example.imrrp_back_end.entity.Admin;

/**
 * 管理员服务接口
 *
 * @author YMJ
 */
public interface AdminService extends IService<Admin> {
    
    /**
     * 根据用户名查询管理员
     *
     * @param username 用户名
     * @return 管理员实体
     */
    Admin getByUsername(String username);
    
    /**
     * 将 Admin 实体转换为 AdminInfoDTO
     *
     * @param admin 管理员实体
     * @return 管理员信息 DTO
     */
    AdminInfoDTO convertToAdminInfoDTO(Admin admin);
    

}


