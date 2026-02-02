package com.example.imrrp_back_end.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.imrrp_back_end.dto.NotificationDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.entity.Notification;
import com.example.imrrp_back_end.mapper.NotificationMapper;
import com.example.imrrp_back_end.service.NotificationService;
import com.example.imrrp_back_end.websocket.WebSocketSessionManager;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 通知服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final WebSocketSessionManager sessionManager;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNotification(Long userId, String title, String content, String type, Map<String, Object> payload) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotifyType(type);
        if (!CollectionUtils.isEmpty(payload)) {
            notification.setPayload(JSONObject.toJSONString(payload));
        }
        notification.setReadFlag(0);
        notificationMapper.insert(notification);

        NotificationDTO dto = convert(notification);
        // 【发送通知】插入通知记录后，通过 WebSocket 推送给对应用户
        log.info("【发送通知】userId={} notificationId={} type={} title={}", userId, notification.getId(), type, title);
        sessionManager.sendNotification(userId, dto);
    }

    @Override
    public PageResult<NotificationDTO> listNotifications(Long userId, Integer page, Integer size) {
        int queryPage = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        Page<Notification> pageParam = new Page<>(queryPage, pageSize);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreatedAt);

        Page<Notification> pageResult = notificationMapper.selectPage(pageParam, wrapper);
        List<NotificationDTO> records = pageResult.getRecords().stream()
                .map(this::convert)
                .collect(Collectors.toList());
        return new PageResult<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null || !notification.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该通知");
        }
        if (notification.getReadFlag() != null && notification.getReadFlag() == 1) {
            return;
        }
        notification.setReadFlag(1);
        notificationMapper.updateById(notification);
    }

    private NotificationDTO convert(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setContent(notification.getContent());
        dto.setNotifyType(notification.getNotifyType());
        dto.setReadFlag(notification.getReadFlag());
        dto.setCreatedAt(notification.getCreatedAt());
        if (StringUtils.hasText(notification.getPayload())) {
            dto.setPayload(JSONObject.parseObject(notification.getPayload()));
        }
        return dto;
    }
}

