package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.DoctorSearchDTO;
import com.example.imrrp_back_end.service.DoctorService;
import com.example.imrrp_back_end.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 医生控制器
 * 
 * @author YMJ
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    
    @Autowired
    private DoctorService doctorService;
    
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
     * 搜索医生列表
     * 
     * @param scope 筛选范围：district-同区县, city-同城市, province-同省份, all-全部（默认district）
     * @param keyword 关键字（用于匹配医生擅长领域关键词）
     * @param page 页码（从1开始，默认1）
     * @param size 每页数量（默认10）
     * @param request HTTP请求
     * @return 医生列表
     */
    @GetMapping("/search")
    public Result<Map<String, Object>> searchDoctors(
            @RequestParam(required = false, defaultValue = "district") String scope,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            
            // 如果用户未登录，也可以搜索，但不按区域筛选
            if (userId == null && !"all".equals(scope)) {
                scope = "all";
            }
            
            // 处理 keyword 为 "undefined" 字符串的情况，转换为 null
            if (keyword != null && ("undefined".equalsIgnoreCase(keyword) || keyword.trim().isEmpty())) {
                keyword = null;
            }
            
            List<DoctorSearchDTO> doctors = doctorService.searchDoctors(userId, scope, keyword, page, size);
            Long total = doctorService.countDoctors(userId, scope, keyword);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", doctors);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            
            return Result.success("查询成功", result);
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }
}

