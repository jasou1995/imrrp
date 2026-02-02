package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.AppointmentCreateDTO;
import com.example.imrrp_back_end.dto.AppointmentDTO;
import com.example.imrrp_back_end.dto.AppointmentResponseDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.service.AppointmentService;
import com.example.imrrp_back_end.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 预约控制器（用户端和医生端）
 * 
 * @author YMJ
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.getUserIdFromToken(token);
        }
        return null;
    }
    
    /**
     * 创建预约
     */
    @PostMapping
    public Result<AppointmentDTO> createAppointment(
            @Valid @RequestBody AppointmentCreateDTO createDTO,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            AppointmentDTO appointment = appointmentService.createAppointment(userId, createDTO);
            return Result.success("预约成功，等待医生确认", appointment);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 获取患者预约列表
     */
    @GetMapping("/patient")
    public Result<PageResult<AppointmentDTO>> getPatientAppointments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            PageResult<AppointmentDTO> result = appointmentService.getPatientAppointments(userId, status, page, size);
            return Result.success("获取成功", result);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 获取医生预约列表
     */
    @GetMapping("/doctor")
    public Result<PageResult<AppointmentDTO>> getDoctorAppointments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            PageResult<AppointmentDTO> result = appointmentService.getDoctorAppointments(userId, status, page, size);
            return Result.success("获取成功", result);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public Result<AppointmentDTO> getAppointmentDetail(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            AppointmentDTO appointment = appointmentService.getAppointmentDetail(id, userId);
            return Result.success("获取成功", appointment);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 医生回复预约（接受或拒绝）
     */
    @PutMapping("/{id}/respond")
    public Result<AppointmentDTO> respondAppointment(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentResponseDTO responseDTO,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            AppointmentDTO appointment = appointmentService.respondAppointment(id, userId, responseDTO);
            String message = responseDTO.getAccept() ? "已接受预约" : "已拒绝预约";
            return Result.success(message, appointment);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 患者取消预约
     */
    @PutMapping("/{id}/cancel")
    public Result<AppointmentDTO> cancelAppointment(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            AppointmentDTO appointment = appointmentService.cancelAppointment(id, userId);
            return Result.success("取消成功", appointment);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 患者确认完成就诊
     */
    @PutMapping("/{id}/complete")
    public Result<AppointmentDTO> completeAppointment(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            AppointmentDTO appointment = appointmentService.completeAppointment(id, userId);
            return Result.success("确认完成", appointment);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}

