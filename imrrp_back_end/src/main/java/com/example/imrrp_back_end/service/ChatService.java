package com.example.imrrp_back_end.service;

import com.example.imrrp_back_end.dto.ChatMessageDTO;
import com.example.imrrp_back_end.dto.ChatSessionDTO;
import com.example.imrrp_back_end.dto.PatientContextDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.entity.Appointment;
import com.example.imrrp_back_end.entity.User;
import java.util.List;

/**
 * 医患聊天服务
 */
public interface ChatService {

    ChatSessionDTO getOrCreateSession(Long patientId, Long doctorId, Long requesterId);

    PageResult<ChatSessionDTO> listSessions(Long userId, String role, Integer page, Integer size);

    List<ChatMessageDTO> listMessages(Long sessionId, Long userId, Long lastMessageId, Integer size);

    ChatMessageDTO sendTextMessage(Long sessionId, Long senderId, String content, String messageType);

    void markSessionAsRead(Long sessionId, Long userId, String role);

    void sendAppointmentCreatedMessage(Appointment appointment, User patient, User doctor);

    void sendAppointmentStatusMessage(
            Appointment appointment,
            User patient,
            User doctor,
            String systemTag,
            String content,
            String triggerRole);

    PatientContextDTO loadPatientContext(Long sessionId, Long requesterId);
}

