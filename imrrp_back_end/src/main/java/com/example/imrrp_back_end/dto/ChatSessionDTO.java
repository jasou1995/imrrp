package com.example.imrrp_back_end.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 聊天会话 DTO
 */
@Data
public class ChatSessionDTO implements Serializable {

    private Long sessionId;

    private Long patientId;

    private String patientName;

    private String patientAvatar;

    private Long doctorId;

    private String doctorName;

    private String doctorAvatar;

    private String targetRole;

    private Long targetUserId;

    private String targetName;

    private String targetAvatar;

    private String lastMessagePreview;

    private String lastMessageType;

    private String lastMessageFrom;

    private LocalDateTime lastMessageTime;

    private Integer unreadCount;
}

