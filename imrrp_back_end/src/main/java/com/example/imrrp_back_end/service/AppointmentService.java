package com.example.imrrp_back_end.service;

import com.example.imrrp_back_end.dto.AppointmentCreateDTO;
import com.example.imrrp_back_end.dto.AppointmentDTO;
import com.example.imrrp_back_end.dto.AppointmentResponseDTO;
import com.example.imrrp_back_end.dto.PageResult;

/**
 * 预约服务接口
 *
 * @author YMJ
 */
public interface AppointmentService {
    
    /**
     * 创建预约
     *
     * @param patientId 患者 ID
     * @param createDTO 创建参数
     * @return 预约 DTO
     */
    AppointmentDTO createAppointment(Long patientId, AppointmentCreateDTO createDTO);
    
    /**
     * 获取患者预约列表
     *
     * @param patientId 患者 ID
     * @param status    状态筛选（可选）
     * @param page      页码
     * @param size      每页数量
     * @return 分页结果
     */
    PageResult<AppointmentDTO> getPatientAppointments(Long patientId, String status, Integer page, Integer size);
    
    /**
     * 获取医生预约列表
     *
     * @param doctorId 医生 ID
     * @param status   状态筛选（可选）
     * @param page     页码
     * @param size     每页数量
     * @return 分页结果
     */
    PageResult<AppointmentDTO> getDoctorAppointments(Long doctorId, String status, Integer page, Integer size);
    
    /**
     * 获取预约详情
     *
     * @param appointmentId 预约 ID
     * @param userId        当前用户 ID（用于权限校验）
     * @return 预约 DTO
     */
    AppointmentDTO getAppointmentDetail(Long appointmentId, Long userId);
    
    /**
     * 医生回复预约（接受或拒绝）
     *
     * @param appointmentId 预约 ID
     * @param doctorId      医生 ID
     * @param responseDTO   回复 DTO
     * @return 预约 DTO
     */
    AppointmentDTO respondAppointment(Long appointmentId, Long doctorId, AppointmentResponseDTO responseDTO);
    
    /**
     * 患者取消预约
     *
     * @param appointmentId 预约 ID
     * @param patientId     患者 ID
     * @return 预约 DTO
     */
    AppointmentDTO cancelAppointment(Long appointmentId, Long patientId);
    
    /**
     * 患者确认就诊完成
     *
     * @param appointmentId 预约 ID
     * @param patientId     患者 ID
     * @return 预约 DTO
     */
    AppointmentDTO completeAppointment(Long appointmentId, Long patientId);
    
    /**
     * 自动完成超过 15 天的待就诊预约
     */
    void autoCompleteAppointments();
    
    /**
     * 管理端查询所有预约（支持多条件过滤）
     *
     * @param keyword   搜索关键字（患者昵称或医生姓名）
     * @param status    状态筛选
     * @param startDate 开始时间（可选）
     * @param endDate   结束时间（可选）
     * @param page      页码
     * @param size      每页数量
     * @return 分页结果
     */
    PageResult<AppointmentDTO> getAllAppointments(String keyword, String status, 
                                                   java.time.LocalDateTime startDate, 
                                                   java.time.LocalDateTime endDate, 
                                                   Integer page, Integer size);
}


