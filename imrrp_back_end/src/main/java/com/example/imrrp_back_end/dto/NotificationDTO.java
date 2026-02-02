package com.example.imrrp_back_end.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.Data;

/**
 * 通知 DTO
 */
@Data
public class NotificationDTO implements Serializable {

    private Long id;

    private String title;

    private String content;

    private String notifyType;

    private Map<String, Object> payload;

    private Integer readFlag;

    private LocalDateTime createdAt;
}

