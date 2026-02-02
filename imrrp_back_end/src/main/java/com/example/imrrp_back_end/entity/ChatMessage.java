package com.example.imrrp_back_end.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 聊天消息实体
 */
@Data
@TableName("tb_chat_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long senderId;

    private Long receiverId;

    /**
     * 发送方类型：patient / doctor / system
     */
    private String senderType;

    /**
     * 消息类型：TEXT / IMAGE / SYSTEM
     */
    private String messageType;

    /**
     * 系统消息标签（如 APPOINTMENT_CREATED）
     */
    private String systemTag;

    private String content;

    private String extraData;

    private Integer readFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

