package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.DoctorSearchDTO;
import com.example.imrrp_back_end.service.AiAppointmentService;
import com.example.imrrp_back_end.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI智能预约控制器
 * 
 * @author YMJ
 */
@RestController
@RequestMapping("/api/appointment/ai")
public class AiAppointmentController {
    
    @Autowired
    private AiAppointmentService aiAppointmentService;
    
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
     * AI智能推荐医生
     * 
     * @param requestBody 请求体，包含description字段
     * @param request HTTP请求
     * @return 推荐的医生列表
     */
    @PostMapping("/recommend")
    public Result<Map<String, Object>> recommendDoctors(
            @RequestBody Map<String, String> requestBody,
            HttpServletRequest request) {
        try {
            String description = requestBody != null ? requestBody.get("description") : null;
            
            // 验证描述不为空
            if (!StringUtils.hasText(description) || description.trim().isEmpty()) {
                return Result.fail("请描述您的症状或需求");
            }
            
            // 获取当前用户ID
            Long userId = getCurrentUserId(request);
            
            // 调用服务获取推荐医生
            List<DoctorSearchDTO> doctors = aiAppointmentService.recommendDoctors(userId, description.trim());
            
            Map<String, Object> result = new HashMap<>();
            result.put("doctors", doctors);
            result.put("count", doctors.size());
            result.put("hasRecommendations", !doctors.isEmpty());
            
            if (doctors.isEmpty()) {
                return Result.success("未找到匹配的医生，建议您尝试自主预约", result);
            } else {
                return Result.success("推荐成功", result);
            }
        } catch (Exception e) {
            return Result.fail("推荐失败: " + e.getMessage());
        }
    }
}

