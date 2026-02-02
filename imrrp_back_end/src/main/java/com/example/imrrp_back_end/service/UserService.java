package com.example.imrrp_back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.*;
import com.example.imrrp_back_end.entity.User;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author YMJ
 */
public interface UserService extends IService<User> {
    
    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户实体
     */
    User getByUsername(String username);
    
    /**
     * 根据手机号查询用户
     *
     * @param contact 手机号
     * @return 用户实体
     */
    User getByContact(String contact);
    
    /**
     * 注册用户
     *
     * @param registerDTO 注册 DTO
     * @return 用户信息 DTO
     */
    UserInfoDTO register(RegisterDTO registerDTO);
    
    /**
     * 将 User 实体转换为 UserInfoDTO
     *
     * @param user 用户实体
     * @return 用户信息 DTO
     */
    UserInfoDTO convertToUserInfoDTO(User user);
    
    /**
     * 更新最后登录信息
     *
     * @param userId 用户 ID
     */
    void updateLastLoginInfo(Long userId);

    /**
     * 获取医生列表
     *
     * @param keyword 关键字
     * @param certificateStatus    认证状态
     * @param page      页码
     * @param size      每页数量
     * @return 分页结果
     */
    PageResult<DoctorAdminDTO> listDoctors(Integer page, Integer size, String keyword, Integer certificateStatus);

    /**
     * 审核医生资质
     *
     * @param id 医生ID
     * @param request    审核DTO
     * @return 审核结果
     */
    Result<DoctorAdminDTO> auditDoctorCertificate(Long id, DoctorCertificateAuditRequest request);




}





