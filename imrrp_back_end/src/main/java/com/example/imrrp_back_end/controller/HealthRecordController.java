package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.HealthRecordDTO;
import com.example.imrrp_back_end.dto.RecognizeMedicalDTO;
import com.example.imrrp_back_end.dto.RecognizeReportDTO;
import com.example.imrrp_back_end.service.HealthRecordService;
import com.example.imrrp_back_end.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康记录控制器
 * 
 * @author YMJ
 */
@RestController
@RequestMapping("/api/health")
public class HealthRecordController {
    
    @Autowired
    private HealthRecordService healthRecordService;
    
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
     * 获取健康记录列表
     * 
     * @param category 分类：report-检查报告, medical-病历, allergy-过敏史, medicine-用药记录
     * @param request HTTP请求
     * @return 健康记录列表
     */
    @GetMapping("/records")
    public Result<List<HealthRecordDTO>> getRecords(
            @RequestParam String category,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            List<HealthRecordDTO> records = healthRecordService.getRecords(userId, category);
            return Result.success("获取成功", records);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 创建健康记录
     * 
     * @param recordDTO 健康记录DTO
     * @param request HTTP请求
     * @return 创建的健康记录
     */
    @PostMapping("/records")
    public Result<HealthRecordDTO> createRecord(
            @Valid @RequestBody HealthRecordDTO recordDTO,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            HealthRecordDTO record = healthRecordService.createRecord(userId, recordDTO);
            return Result.success("创建成功", record);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 更新健康记录
     * 
     * @param id 记录ID
     * @param recordDTO 健康记录DTO
     * @param request HTTP请求
     * @return 更新后的健康记录
     */
    @PutMapping("/records/{id}")
    public Result<HealthRecordDTO> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody HealthRecordDTO recordDTO,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            HealthRecordDTO record = healthRecordService.updateRecord(userId, id, recordDTO);
            return Result.success("更新成功", record);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 删除健康记录
     * 
     * @param id 记录ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/records/{id}")
    public Result<Void> deleteRecord(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.fail("未登录或登录已过期");
            }
            
            healthRecordService.deleteRecord(userId, id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 识别检查报告图片
     * 
     * @param file 检查报告图片文件
     * @return 识别结果
     */
    @PostMapping(value = "/recognize/report", consumes = "multipart/form-data")
    public Result<RecognizeReportDTO> recognizeReport(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.fail("请上传检查报告图片");
            }
            RecognizeReportDTO result = healthRecordService.recognizeReport(file);
            return Result.success("识别成功", result);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 识别病历图片
     * 
     * @param file 病历图片文件
     * @return 识别结果
     */
    @PostMapping(value = "/recognize/medical", consumes = "multipart/form-data")
    public Result<RecognizeMedicalDTO> recognizeMedicalRecord(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.fail("请上传病历图片");
            }
            RecognizeMedicalDTO result = healthRecordService.recognizeMedicalRecord(file);
            return Result.success("识别成功", result);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}

