package com.example.imrrp_back_end.service;

import com.example.imrrp_back_end.dto.NotificationDTO;
import com.example.imrrp_back_end.dto.PageResult;
import java.util.Map;

/**
 * 系统通知服务
 */
public interface NotificationService {

    void createNotification(Long userId, String title, String content, String type, Map<String, Object> payload);

    PageResult<NotificationDTO> listNotifications(Long userId, Integer page, Integer size);

    void markAsRead(Long notificationId, Long userId);
}

