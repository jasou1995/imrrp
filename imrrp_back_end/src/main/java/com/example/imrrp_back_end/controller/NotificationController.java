package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.NotificationDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.service.NotificationService;
import com.example.imrrp_back_end.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统通知接口
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<PageResult<NotificationDTO>> listNotifications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        PageResult<NotificationDTO> result = notificationService.listNotifications(currentUserId, page, size);
        return Result.success(result);
    }

    @PutMapping("/{id}/read")
    public Result<String> markRead(@PathVariable("id") Long notificationId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        notificationService.markAsRead(notificationId, currentUserId);
        return Result.success("操作成功", null);
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null) {
            token = request.getParameter("token");
        }
        if (token == null) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}

