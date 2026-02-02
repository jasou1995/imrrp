package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.AppointmentDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.service.AppointmentService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 管理端预约管理控制器
 *
 * @author YMJ
 */
@RestController
@Validated
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    /** 获取预约记录分页列表 */
    @GetMapping
    public Result<PageResult<AppointmentDTO>> listAppointments(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于 0") Integer page,
            @RequestParam(defaultValue = "10") @Positive(message = "每页条数必须大于 0") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 将日期字符串（yyyy-MM-dd）转换为 LocalDateTime
            // startDateTime=>00:00:00 endDateTime=>23:59:59
            LocalDateTime startDateTime = null;
            LocalDateTime endDateTime = null;
            
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    LocalDate date = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    startDateTime = date.atStartOfDay();
                } catch (Exception e) {
                }
            }
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    LocalDate date = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    endDateTime = date.atTime(23, 59, 59);
                } catch (Exception e) {
                }
            }
            
            PageResult<AppointmentDTO> result = appointmentService.getAllAppointments(
                    keyword, status, startDateTime, endDateTime, page, size);
            return Result.success("获取成功", result);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /** 获取预约详情 */
    @GetMapping("/{id}")
    public Result<AppointmentDTO> getAppointmentDetail(@PathVariable Long id) {
        try {
            // 管理员可查看所有预约，传入 null 作为 userId
            AppointmentDTO appointment = appointmentService.getAppointmentDetail(id, null);
            return Result.success("获取成功", appointment);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}


