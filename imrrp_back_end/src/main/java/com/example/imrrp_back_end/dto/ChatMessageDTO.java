package com.example.imrrp_back_end.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.Data;

/**
 * 聊天消息 DTO
 */
@Data
public class ChatMessageDTO implements Serializable {

    private Long id;

    private Long sessionId;

    private Long senderId;

    private Long receiverId;

    private String senderType;

    private String messageType;

    private String systemTag;

    private String content;

    private Map<String, Object> extraData;

    private Integer readFlag;

    private LocalDateTime createdAt;
}

