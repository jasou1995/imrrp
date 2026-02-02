package com.example.imrrp_back_end.websocket;

import com.alibaba.fastjson2.JSONObject;
import com.example.imrrp_back_end.dto.ChatMessageDTO;
import com.example.imrrp_back_end.service.ChatService;
import com.example.imrrp_back_end.service.ArkAiService;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * WebSocket 消息处理器
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionManager sessionManager;
    private final ChatService chatService;
    private final ArkAiService arkAiService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // 【连接建立】尝试解析当前连接用户身份
        Long userId = resolveUserId(session);
        if (userId == null) {
            log.warn("【连接建立失败】无法从 WebSocket 会话中解析用户信息");
            closeSession(session, CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        log.info("【连接建立成功】userId={}", userId);
        sessionManager.register(userId, session);
        log.info("【会话注册】userId={} 的 WebSocket 会话已加入会话管理器", userId);
        sendMessage(session, "CONNECTED", Map.of("userId", userId));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long userId = resolveUserId(session);
        String role = (String) session.getAttributes().get("userRole");
        log.info("【收到消息】userId={} role={} payload={}", userId, role, message.getPayload());
        if (userId == null) {
            sendMessage(session, "ERROR", Map.of("message", "未认证"));
            return;
        }
        try {
            JSONObject payload = JSONObject.parseObject(message.getPayload());
            String action = payload.getString("action");
            log.info("【解析动作】userId={} action={}", userId, action);
            if ("PING".equalsIgnoreCase(action)) {
                log.info("【心跳检测】收到 PING，返回 PONG，userId={}", userId);
                sendMessage(session, "PONG", Map.of("ts", System.currentTimeMillis()));
                return;
            }
            if ("SEND_CHAT".equalsIgnoreCase(action)) {
                Long sessionId = payload.getLong("sessionId");
                String content = payload.getString("content");
                String messageType = payload.getString("messageType");
                log.info("【发送聊天消息】userId={} sessionId={} messageType={} content={}", userId, sessionId, messageType, content);
                ChatMessageDTO dto = chatService.sendTextMessage(sessionId, userId, content, messageType);
                log.info("【发送聊天消息成功】userId={} sessionId={} messageId={}", userId, sessionId, dto.getId());
                sendMessage(session, "MESSAGE_SENT", dto);
                return;
            }
            if ("MARK_READ".equalsIgnoreCase(action)) {
                Long sessionId = payload.getLong("sessionId");
                log.info("【标记已读】userId={} sessionId={} role={}", userId, sessionId, role);
                chatService.markSessionAsRead(sessionId, userId, role);
                sendMessage(session, "READ_OK", Map.of("sessionId", sessionId));
                return;
            }
            if ("AI_CONSULT".equalsIgnoreCase(action)) {
                String question = payload.getString("question");
                log.info("【AI健康咨询】userId={} question={}", userId, question);
                if (question == null || question.trim().isEmpty()) {
                    sendMessage(session, "AI_CONSULT_ERROR", Map.of("message", "问题不能为空"));
                    return;
                }
                // 异步处理流式响应，避免阻塞 WebSocket 线程
                CompletableFuture.runAsync(() -> {
                    try {
                        sendMessage(session, "AI_CONSULT_START", Map.of("question", question));
                        arkAiService.streamHealthConsultation(
                            question,
                            // onChunk: 每个数据块到达时
                            chunk -> {
                                log.debug("【AI流式响应】收到数据块: {}", chunk);
                                sendMessage(session, "AI_CONSULT_CHUNK", Map.of("chunk", chunk));
                            },
                            // onComplete: 完成时
                            fullContent -> {
                                log.info("【AI健康咨询完成】userId={} 总长度={}", userId, fullContent.length());
                                sendMessage(session, "AI_CONSULT_COMPLETE", Map.of("content", fullContent));
                            },
                            // onError: 错误时
                            error -> {
                                log.error("【AI健康咨询错误】userId={} error={}", userId, error);
                                sendMessage(session, "AI_CONSULT_ERROR", Map.of("message", error));
                            }
                        );
                    } catch (Exception e) {
                        log.error("【AI健康咨询异常】userId={} exception={}", userId, e.getMessage(), e);
                        sendMessage(session, "AI_CONSULT_ERROR", Map.of("message", "咨询服务异常: " + e.getMessage()));
                    }
                });
                return;
            }
            log.warn("【未知动作】userId={} action={}", userId, action);
            sendMessage(session, "ERROR", Map.of("message", "未知动作"));
        } catch (Exception e) {
            log.error("【消息处理异常】处理 WebSocket 消息失败: {}", e.getMessage(), e);
            sendMessage(session, "ERROR", Map.of("message", e.getMessage()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = resolveUserId(session);
        if (userId != null) {
            sessionManager.remove(userId, session);
            log.info("【连接关闭】userId={} status={}", userId, status);
        } else {
            log.warn("【连接关闭】未知用户连接关闭，status={}", status);
        }
    }

    private Long resolveUserId(WebSocketSession session) {
        Object userIdAttr = session.getAttributes().get("userId");
        if (userIdAttr instanceof Long) {
            return (Long) userIdAttr;
        }
        if (userIdAttr instanceof Integer) {
            return ((Integer) userIdAttr).longValue();
        }
        return null;
    }

    private void sendMessage(WebSocketSession session, String type, Object data) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            String payload = JSONObject.toJSONString(Map.of("type", type, "data", data));
            log.info("【发送消息】type={} payload={}", type, payload);
            session.sendMessage(new TextMessage(payload));
        } catch (IOException e) {
            log.warn("【发送消息失败】type={} error={}", type, e.getMessage());
        }
    }

    private void closeSession(WebSocketSession session, CloseStatus status) {
        try {
            log.info("【关闭会话】status={}", status);
            session.close(status);
        } catch (IOException e) {
            log.warn("【关闭会话失败】status={} error={}", status, e.getMessage());
        }
    }
}

