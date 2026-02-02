package com.example.imrrp_back_end.websocket;

import com.alibaba.fastjson2.JSON;
import com.example.imrrp_back_end.dto.ChatMessageDTO;
import com.example.imrrp_back_end.dto.ChatSessionDTO;
import com.example.imrrp_back_end.dto.NotificationDTO;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * WebSocket 会话管理器
 * @author YMJ
 */
@Component
@Slf4j
public class WebSocketSessionManager {

    private final Map<Long, Set<WebSocketSession>> sessionStore = new ConcurrentHashMap<>();

    public void register(Long userId, WebSocketSession session) {
        //【会话注册】将当前用户的WebSocket会话保存起来
        sessionStore.computeIfAbsent(userId, key -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
                .add(session);
        log.info("【会话注册】userId={} 当前连接数={}", userId, sessionStore.get(userId).size());
    }

    public void remove(Long userId, WebSocketSession session) {
        Set<WebSocketSession> sessions = sessionStore.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                sessionStore.remove(userId);
                log.info("【会话移除】userId={} 所有连接已关闭，移除会话记录", userId);
            } else {
                log.info("【会话移除】userId={} 剩余连接数={}", userId, sessions.size());
            }
        }
    }

    public void sendChatMessage(ChatMessageDTO message, Long... userIds) {
        //【发送聊天消息】给指定用户推送聊天内容
        sendToUsers("CHAT_MESSAGE", message, userIds);
    }

    public void sendSessionUpdate(Long userId, ChatSessionDTO sessionDTO) {
        // 【会话更新】通知客户端会话列表发生变更
        sendToUsers("SESSION_UPDATED", sessionDTO, userId);
    }

    public void sendNotification(Long userId, NotificationDTO notificationDTO) {
        // 【发送通知】给用户推送一条通知消息
        sendToUsers("NOTIFICATION", notificationDTO, userId);
    }

    public void sendSystemPing(Long userId) {
        // 【系统心跳】主动给指定用户发送心跳包，检测连接是否存活
        sendToUsers("PING", Collections.singletonMap("ts", System.currentTimeMillis()), userId);
    }

    private void sendToUsers(String type, Object data, Long... userIds) {
        if (userIds == null || userIds.length == 0) {
            return;
        }
        String payload = JSON.toJSONString(Map.of("type", type, "data", data));
        log.info("【群发消息】type={} userIds={} payload={}", type, Arrays.toString(userIds), payload);
        Arrays.stream(userIds)
                .distinct()
                .forEach(userId -> {
                    Set<WebSocketSession> sessions = sessionStore.get(userId);
                    if (sessions == null) {
                        log.info("【群发消息】userId={} 当前无在线会话，跳过发送", userId);
                        return;
                    }
                    sessions.forEach(session -> {
                        if (!session.isOpen()) {
                            log.info("【群发消息】发现已关闭会话，跳过发送 userId={}", userId);
                            return;
                        }
                        try {
                            session.sendMessage(new TextMessage(payload));
                        } catch (IOException e) {
                            log.warn("【群发消息失败】type={} userId={} error={}", type, userId, e.getMessage());
                        }
                    });
                });
    }
}

