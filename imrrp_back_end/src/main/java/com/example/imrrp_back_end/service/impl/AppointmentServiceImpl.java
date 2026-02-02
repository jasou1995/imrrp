package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.dto.AppointmentCreateDTO;
import com.example.imrrp_back_end.dto.AppointmentDTO;
import com.example.imrrp_back_end.dto.AppointmentResponseDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.entity.Appointment;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.mapper.AppointmentMapper;
import com.example.imrrp_back_end.mapper.UserMapper;
import com.example.imrrp_back_end.service.AppointmentService;
import com.example.imrrp_back_end.service.ChatService;
import com.example.imrrp_back_end.service.NotificationService;
import lombok.extern.java.Log;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务实现类
 *
 * @author YMJ
 */
@Service
@Log
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentDTO createAppointment(Long patientId, AppointmentCreateDTO createDTO) {
        // 校验医生是否存在
        User doctor = userMapper.selectById(createDTO.getDoctorId());
        if (doctor == null) {
            throw new RuntimeException("医生不存在");
        }
        if (!"doctor".equals(doctor.getUserType())) {
            throw new RuntimeException("该用户不是医生");
        }
        
        // 创建预约
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(createDTO.getDoctorId());
        appointment.setAppointmentTime(createDTO.getAppointmentTime());
        appointment.setSymptomDescription(createDTO.getSymptomDescription());
        appointment.setRemark(createDTO.getRemark());
        appointment.setStatus("booked"); // 初始状态：已预约
        
        this.save(appointment);
        
        User patient = userMapper.selectById(patientId);
        chatService.sendAppointmentCreatedMessage(appointment, patient, doctor);
        notifyDoctorNewAppointment(appointment, patient, doctor);
        notifyPatientSubmit(appointment, patient, doctor);
        return convertToDTO(appointment);
    }
    
    @Override
    public PageResult<AppointmentDTO> getPatientAppointments(Long patientId, String status, Integer page, Integer size) {
        Page<Appointment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        // 鍙湁褰?patientId 涓嶄负 null 鏃舵墠娣诲姞璇ユ潯浠?
        if (patientId != null) {
            wrapper.eq(Appointment::getPatientId, patientId);
        }
        if (StringUtils.hasText(status) && !"all".equals(status) && !status.isEmpty()) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getCreatedAt);
        
        IPage<Appointment> pageResult = this.page(pageParam, wrapper);
        
        List<AppointmentDTO> records = pageResult.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                records
        );
    }
    
    @Override
    public PageResult<AppointmentDTO> getDoctorAppointments(Long doctorId, String status, Integer page, Integer size) {
        Page<Appointment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getDoctorId, doctorId);
        if (StringUtils.hasText(status) && !"all".equals(status)) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getCreatedAt);
        
        IPage<Appointment> pageResult = this.page(pageParam, wrapper);
        
        List<AppointmentDTO> records = pageResult.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                records
        );
    }
    
    @Override
    public AppointmentDTO getAppointmentDetail(Long appointmentId, Long userId) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        
        // 校验权限：仅患者或对应医生可查看；userId 为空说明为管理员，跳过校验
        if (userId != null && !appointment.getPatientId().equals(userId) && !appointment.getDoctorId().equals(userId)) {
            throw new RuntimeException("无权查看该预约");
        }
        
        return convertToDTO(appointment);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentDTO respondAppointment(Long appointmentId, Long doctorId, AppointmentResponseDTO responseDTO) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new RuntimeException("无权操作该预约");
        }
        
        if (!"booked".equals(appointment.getStatus())) {
            throw new RuntimeException("该预约状态不允许此操作");
        }
        
        User patient = userMapper.selectById(appointment.getPatientId());
        User doctor = userMapper.selectById(doctorId);
        
        if (responseDTO.getAccept()) {
            // 接受预约 -> 变更为待就诊
            appointment.setStatus("pending");
        } else {
            // 拒绝预约 -> 变更为已取消
            appointment.setStatus("cancelled");
            appointment.setCancelledAt(LocalDateTime.now());
        }
        notifyPatientDoctorRespond(appointment, patient, doctor, responseDTO.getAccept());
        notifyDoctorRespondRecord(appointment, patient, doctor, responseDTO.getAccept());
        appointment.setDoctorResponse(responseDTO.getResponse());
        this.updateById(appointment);
        String respondTag = responseDTO.getAccept() ? "APPOINTMENT_ACCEPTED" : "APPOINTMENT_REJECTED";
        String respondContent = responseDTO.getAccept()
                ? String.format("%s 已接受本次预约，请按时就诊。", safeName(doctor.getNickname()))
                : String.format("%s 拒绝了本次预约，原因：%s",
                safeName(doctor.getNickname()),
                StringUtils.hasText(responseDTO.getResponse()) ? responseDTO.getResponse() : "未提供");
        chatService.sendAppointmentStatusMessage(appointment, patient, doctor, respondTag, respondContent, "doctor");
        
        return convertToDTO(appointment);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentDTO cancelAppointment(Long appointmentId, Long patientId) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!appointment.getPatientId().equals(patientId)) {
            throw new RuntimeException("无权操作该预约");
        }
        
        if (!"booked".equals(appointment.getStatus()) && !"pending".equals(appointment.getStatus())) {
            throw new RuntimeException("该预约状态不允许取消");
        }
        
        User doctor = userMapper.selectById(appointment.getDoctorId());
        User patient = userMapper.selectById(patientId);
        appointment.setStatus("cancelled");
        appointment.setCancelledAt(LocalDateTime.now());
        this.updateById(appointment);
        notifyDoctorPatientCancel(appointment, patient, doctor);
        notifyPatientStatusChanged(appointment, patient, doctor, "cancelled");
        chatService.sendAppointmentStatusMessage(
                appointment,
                patient,
                doctor,
                "APPOINTMENT_CANCELLED",
                String.format("患者 %s 已取消本次预约。", safeName(patient.getNickname())),
                "patient");
        
        return convertToDTO(appointment);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentDTO completeAppointment(Long appointmentId, Long patientId) {
        Appointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!appointment.getPatientId().equals(patientId)) {
            throw new RuntimeException("无权操作该预约");
        }
        
        if (!"pending".equals(appointment.getStatus())) {
            throw new RuntimeException("只有待就诊状态的预约才能确认完成");
        }
        
        User doctor = userMapper.selectById(appointment.getDoctorId());
        User patient = userMapper.selectById(patientId);
        appointment.setStatus("completed");
        appointment.setCompletedAt(LocalDateTime.now());
        this.updateById(appointment);
        notifyDoctorPatientComplete(appointment, patient, doctor);
        chatService.sendAppointmentStatusMessage(
                appointment,
                patient,
                doctor,
                "APPOINTMENT_COMPLETED",
                String.format("患者 %s 已确认本次预约完成。", safeName(patient.getNickname())),
                "patient");
        
        return convertToDTO(appointment);
    }
    
    @Override
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨 2 点执行
    @Transactional(rollbackFor = Exception.class)
    public void autoCompleteAppointments() {
        LocalDateTime thresholdTime = LocalDateTime.now().minusDays(15);
        
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getStatus, "pending")
               .le(Appointment::getAppointmentTime, thresholdTime);
        
        List<Appointment> appointments = this.list(wrapper);
        
        for (Appointment appointment : appointments) {
            appointment.setStatus("completed");
            appointment.setCompletedAt(LocalDateTime.now());
            this.updateById(appointment);
        }
        
        if (!appointments.isEmpty()) {
            log.info("自动完成 " + appointments.size() + " 条超过 15 天的待就诊预约");
        }
    }
    
    @Override
    public PageResult<AppointmentDTO> getAllAppointments(String keyword, String status, 
                                                          LocalDateTime startDate, 
                                                          LocalDateTime endDate, 
                                                          Integer page, Integer size) {
        Page<Appointment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        
        // 如有关键词，优先查询匹配的用户 ID
        if (StringUtils.hasText(keyword)) {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User> userWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            userWrapper.like(User::getNickname, keyword);
            List<User> matchedUsers = userMapper.selectList(userWrapper);
            
            if (matchedUsers.isEmpty()) {
                // 如果没有匹配的用户，返回空结果
                return new PageResult<>(page, size, 0L, new java.util.ArrayList<>());
            }
            
            List<Long> userIds = matchedUsers.stream()
                    .map(User::getId)
                    .collect(Collectors.toList());
            
        // 查询患者 ID 或医生 ID 匹配的预约
            wrapper.and(w -> w.in(Appointment::getPatientId, userIds)
                            .or()
                            .in(Appointment::getDoctorId, userIds));
        }
        
        // 状态筛选
        if (StringUtils.hasText(status) && !"all".equals(status) && !status.isEmpty()) {
            wrapper.eq(Appointment::getStatus, status);
        }
        
        // 根据预约时间筛选日期范围
        if (startDate != null) {
            wrapper.ge(Appointment::getAppointmentTime, startDate);
        }
        if (endDate != null) {
            wrapper.le(Appointment::getAppointmentTime, endDate);
        }
        
        wrapper.orderByDesc(Appointment::getCreatedAt);
        
        IPage<Appointment> pageResult = this.page(pageParam, wrapper);
        
        List<AppointmentDTO> records = pageResult.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                records
        );
    }
    
    /**
     * 转换为 DTO
     */
    private AppointmentDTO convertToDTO(Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        BeanUtils.copyProperties(appointment, dto);
        
        // 查询患者信息
        User patient = userMapper.selectById(appointment.getPatientId());
        if (patient != null) {
            dto.setPatientName(patient.getNickname());
            dto.setPatientAvatar(patient.getAvatar());
        }
        
        // 查询医生信息
        User doctor = userMapper.selectById(appointment.getDoctorId());
        if (doctor != null) {
            dto.setDoctorName(doctor.getNickname());
            dto.setDoctorAvatar(doctor.getAvatar());
        }
        
        return dto;
    }
    
    private void notifyDoctorNewAppointment(Appointment appointment, User patient, User doctor) {
        if (doctor == null || patient == null) {
            return;
        }
        notificationService.createNotification(
                doctor.getId(),
                "收到新的预约请求",
                String.format("患者 %s（%s）向您预约 %s",
                        safeName(patient.getNickname()),
                        safeValue(patient.getContact()),
                        appointment.getAppointmentTime()),
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, "CREATED")
        );
    }
    
    private void notifyPatientSubmit(Appointment appointment, User patient, User doctor) {
        if (patient == null || doctor == null) {
            return;
        }
        notificationService.createNotification(
                patient.getId(),
                "预约提交成功",
                String.format("已向 %s 发起预约，等待医生确认。", safeName(doctor.getNickname())),
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, "SUBMITTED")
        );
    }
    
    private void notifyPatientDoctorRespond(Appointment appointment, User patient, User doctor, boolean accepted) {
        if (patient == null || doctor == null) {
            return;
        }
        String title = accepted ? "医生已确认预约" : "医生拒绝了预约";
        String content = accepted
                ? String.format("%s 已确认您的预约，请按时就诊。", safeName(doctor.getNickname()))
                : String.format("%s 拒绝了本次预约，原因：%s",
                safeName(doctor.getNickname()),
                appointment.getDoctorResponse() == null ? "未提供" : appointment.getDoctorResponse());
        notificationService.createNotification(
                patient.getId(),
                title,
                content,
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, accepted ? "DOCTOR_ACCEPT" : "DOCTOR_REJECT")
        );
    }
    
    private void notifyDoctorRespondRecord(Appointment appointment, User patient, User doctor, boolean accepted) {
        if (doctor == null || patient == null) {
            return;
        }
        notificationService.createNotification(
                doctor.getId(),
                accepted ? "您已确认预约" : "您已拒绝预约",
                String.format("患者 %s 的预约状态已更新为 %s", safeName(patient.getNickname()),
                        accepted ? "待就诊" : "已取消"),
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, accepted ? "DOCTOR_ACCEPT" : "DOCTOR_REJECT")
        );
    }
    
    private void notifyDoctorPatientCancel(Appointment appointment, User patient, User doctor) {
        if (doctor == null || patient == null) {
            return;
        }
        notificationService.createNotification(
                doctor.getId(),
                "患者已取消预约",
                String.format("患者 %s 取消了 %s 的预约。", safeName(patient.getNickname()), appointment.getAppointmentTime()),
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, "PATIENT_CANCEL")
        );
    }
    
    private void notifyPatientStatusChanged(Appointment appointment, User patient, User doctor, String status) {
        if (patient == null || doctor == null) {
            return;
        }
        notificationService.createNotification(
                patient.getId(),
                "预约状态更新",
                String.format("您与 %s 的预约状态已更新为 %s", safeName(doctor.getNickname()), status),
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, status.toUpperCase())
        );
    }
    
    private void notifyDoctorPatientComplete(Appointment appointment, User patient, User doctor) {
        if (doctor == null || patient == null) {
            return;
        }
        notificationService.createNotification(
                doctor.getId(),
                "患者确认就诊完成",
                String.format("患者 %s 已确认本次预约完成。", safeName(patient.getNickname())),
                "APPOINTMENT",
                buildPayload(appointment, patient, doctor, "PATIENT_COMPLETE")
        );
    }
    
    private java.util.Map<String, Object> buildPayload(Appointment appointment, User patient, User doctor, String event) {
        java.util.Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("appointmentId", appointment.getId());
        payload.put("appointmentTime", appointment.getAppointmentTime());
        payload.put("status", appointment.getStatus());
        payload.put("event", event);
        payload.put("patientName", safeName(patient == null ? null : patient.getNickname()));
        payload.put("patientContact", safeValue(patient == null ? null : patient.getContact()));
        payload.put("doctorName", safeName(doctor == null ? null : doctor.getNickname()));
        payload.put("doctorContact", safeValue(doctor == null ? null : doctor.getContact()));
        payload.put("symptomDescription", appointment.getSymptomDescription());
        payload.put("remark", appointment.getRemark());
        payload.put("doctorResponse", appointment.getDoctorResponse());
        return payload;
    }
    
    private String safeName(String value) {
        return value == null ? "未填写" : value;
    }
    
    private String safeValue(String value) {
        return value == null ? "未提供" : value;
    }
}


