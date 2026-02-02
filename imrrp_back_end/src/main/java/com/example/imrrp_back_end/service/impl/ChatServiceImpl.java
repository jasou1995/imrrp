package com.example.imrrp_back_end.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.imrrp_back_end.dto.ChatMessageDTO;
import com.example.imrrp_back_end.dto.ChatSessionDTO;
import com.example.imrrp_back_end.dto.HealthRecordDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.dto.PatientContextDTO;
import com.example.imrrp_back_end.entity.Appointment;
import com.example.imrrp_back_end.entity.ChatMessage;
import com.example.imrrp_back_end.entity.ChatSession;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.mapper.ChatMessageMapper;
import com.example.imrrp_back_end.mapper.ChatSessionMapper;
import com.example.imrrp_back_end.mapper.UserMapper;
import com.example.imrrp_back_end.service.ChatService;
import com.example.imrrp_back_end.service.HealthRecordService;
import com.example.imrrp_back_end.websocket.WebSocketSessionManager;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 聊天服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private static final int DEFAULT_MESSAGE_PAGE_SIZE = 20;

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;
    private final WebSocketSessionManager sessionManager;
    private final HealthRecordService healthRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatSessionDTO getOrCreateSession(Long patientId, Long doctorId, Long requesterId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getPatientId, patientId)
                .eq(ChatSession::getDoctorId, doctorId);
        ChatSession session = chatSessionMapper.selectOne(wrapper);
        if (session == null) {
            session = new ChatSession();
            session.setPatientId(patientId);
            session.setDoctorId(doctorId);
            session.setUnreadDoctor(0);
            session.setUnreadPatient(0);
            chatSessionMapper.insert(session);
        }
        return buildSessionDTO(session, requesterId);
    }

    @Override
    public PageResult<ChatSessionDTO> listSessions(Long userId, String role, Integer page, Integer size) {
        int queryPage = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        Page<ChatSession> pageParam = new Page<>(queryPage, pageSize);
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        if ("doctor".equalsIgnoreCase(role)) {
            wrapper.eq(ChatSession::getDoctorId, userId);
        } else {
            wrapper.eq(ChatSession::getPatientId, userId);
        }
        wrapper.orderByDesc(ChatSession::getUpdatedAt);

        Page<ChatSession> pageResult = chatSessionMapper.selectPage(pageParam, wrapper);
        Set<Long> relatedUserIds = pageResult.getRecords().stream()
                .flatMap(session -> Stream.of(session.getPatientId(), session.getDoctorId()))
                .collect(Collectors.toSet());
        Map<Long, User> cachedUsers = loadUsers(relatedUserIds);
        List<ChatSessionDTO> records = pageResult.getRecords().stream()
                .map(session -> buildSessionDTO(session, userId, cachedUsers))
                .collect(Collectors.toList());
        return new PageResult<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal(), records);
    }

    @Override
    public List<ChatMessageDTO> listMessages(Long sessionId, Long userId, Long lastMessageId, Integer size) {
        ChatSession session = requireSession(sessionId);
        ensureUserInSession(session, userId);

        int fetchSize = size == null || size < 1 ? DEFAULT_MESSAGE_PAGE_SIZE : size;

        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId);
        if (lastMessageId != null) {
            wrapper.lt(ChatMessage::getId, lastMessageId);
        }
        wrapper.orderByDesc(ChatMessage::getId);
        wrapper.last("limit " + fetchSize);

        List<ChatMessage> messages = chatMessageMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(messages)) {
            return Collections.emptyList();
        }
        Collections.reverse(messages);
        return messages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageDTO sendTextMessage(Long sessionId, Long senderId, String content, String messageType) {
        if (!StringUtils.hasText(content)) {
            throw new RuntimeException("消息内容不能为空");
        }
        ChatSession session = requireSession(sessionId);
        ensureUserInSession(session, senderId);

        String senderRole = Objects.equals(session.getPatientId(), senderId) ? "patient" : "doctor";
        Long receiverId = "patient".equals(senderRole) ? session.getDoctorId() : session.getPatientId();

        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setSenderType(senderRole);
        message.setMessageType(StringUtils.hasText(messageType) ? messageType : "TEXT");
        message.setContent(content);
        message.setReadFlag(0);
        chatMessageMapper.insert(message);

        refreshSessionSnapshot(session, message, senderRole);

        ChatMessageDTO dto = convertToDTO(message);
        // 【发送聊天消息】通过 WebSocket 将消息推送给会话双方
        log.info("【发送聊天消息】sessionId={} senderId={} receiverId={} messageId={} messageType={}", sessionId, senderId, receiverId, dto.getId(), dto.getMessageType());
        sessionManager.sendChatMessage(dto, session.getPatientId(), session.getDoctorId());
        // 【会话更新】推送最新会话摘要（最后一条消息、未读数等）
        sendSessionUpdateToParticipants(session);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markSessionAsRead(Long sessionId, Long userId, String role) {
        ChatSession session = requireSession(sessionId);
        ensureUserInSession(session, userId);
        if ("doctor".equalsIgnoreCase(role)) {
            session.setUnreadDoctor(0);
        } else {
            session.setUnreadPatient(0);
        }
        chatSessionMapper.updateById(session);
        // 【标记已读】重置未读数量后，通过 WebSocket 通知会话双方
        log.info("【标记会话已读】sessionId={} userId={} role={}", sessionId, userId, role);
        sendSessionUpdateToParticipants(session);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAppointmentCreatedMessage(Appointment appointment, User patient, User doctor) {
        if (appointment == null || patient == null || doctor == null) {
            return;
        }
        ChatSession session = getOrCreateRawSession(patient.getId(), doctor.getId());
        ChatMessage message = new ChatMessage();
        message.setSessionId(session.getId());
        message.setSenderType("system");
        message.setMessageType("SYSTEM");
        message.setSystemTag("APPOINTMENT_CREATED");

        String content = String.format("患者 %s 向您发起预约",
                patient.getNickname());
        message.setContent(content);

        Map<String, Object> extra = buildAppointmentExtra(appointment, patient, doctor);
        extra.put("event", "APPOINTMENT_CREATED");
        message.setExtraData(JSON.toJSONString(extra));
        message.setReadFlag(0);
        chatMessageMapper.insert(message);

        refreshSessionSnapshot(session, message, "patient");
        chatSessionMapper.updateById(session);

        ChatMessageDTO dto = convertToDTO(message);
        // 【预约系统消息】患者创建预约后，给医生推送一条系统消息
        log.info("【预约系统消息】appointmentId={} patientId={} doctorId={} messageId={}", appointment.getId(), patient.getId(), doctor.getId(), dto.getId());
        sessionManager.sendChatMessage(dto, session.getDoctorId());
        // 【会话更新】更新医生端会话列表信息
        sendSessionUpdateToParticipants(session);
    }

    @Override
    public void sendAppointmentStatusMessage(Appointment appointment, User patient, User doctor, String systemTag, String content, String triggerRole) {
        if (appointment == null || patient == null || doctor == null) {
            return;
        }
        ChatSession session = getOrCreateRawSession(patient.getId(), doctor.getId());
        ChatMessage message = new ChatMessage();
        message.setSessionId(session.getId());
        message.setSenderType("system");
        message.setMessageType("SYSTEM");
        message.setSystemTag(systemTag);
        message.setContent(StringUtils.hasText(content) ? content : "预约状态更新");

        Map<String, Object> extra = buildAppointmentExtra(appointment, patient, doctor);
        extra.put("event", systemTag);
        message.setExtraData(JSON.toJSONString(extra));
        message.setReadFlag(0);
        chatMessageMapper.insert(message);

        String role = "doctor".equalsIgnoreCase(triggerRole) ? "doctor" : "patient";
        refreshSessionSnapshot(session, message, role);
        chatSessionMapper.updateById(session);

        ChatMessageDTO dto = convertToDTO(message);
        log.info("【预约状态系统消息】appointmentId={} tag={} messageId={}", appointment.getId(), systemTag, dto.getId());
        sessionManager.sendChatMessage(dto, session.getPatientId(), session.getDoctorId());
        sendSessionUpdateToParticipants(session);
    }

    @Override
    public PatientContextDTO loadPatientContext(Long sessionId, Long requesterId) {
        ChatSession session = requireSession(sessionId);
        if (!Objects.equals(session.getDoctorId(), requesterId)) {
            throw new RuntimeException("只有医生可以查看患者档案");
        }
        User patient = userMapper.selectById(session.getPatientId());
        if (patient == null) {
            throw new RuntimeException("患者不存在");
        }

        PatientContextDTO contextDTO = new PatientContextDTO();
        contextDTO.setPatientId(patient.getId());
        contextDTO.setPatientName(patient.getNickname());
        contextDTO.setPatientAvatar(patient.getAvatar());
        contextDTO.setContact(patient.getContact());
        contextDTO.setRegion(patient.getRegion());

        Map<String, List<HealthRecordDTO>> recordMap = new HashMap<>();
        recordMap.put("medical", safeList(healthRecordService.getRecords(patient.getId(), "medical")));
        recordMap.put("report", safeList(healthRecordService.getRecords(patient.getId(), "report")));
        recordMap.put("allergy", safeList(healthRecordService.getRecords(patient.getId(), "allergy")));
        recordMap.put("medicine", safeList(healthRecordService.getRecords(patient.getId(), "medicine")));
        contextDTO.setRecords(recordMap);
        return contextDTO;
    }

    private List<HealthRecordDTO> safeList(List<HealthRecordDTO> records) {
        return records == null ? new ArrayList<>() : records;
    }

    private Map<String, Object> buildAppointmentExtra(Appointment appointment, User patient, User doctor) {
        Map<String, Object> extra = new HashMap<>();
        extra.put("appointmentId", appointment.getId());
        extra.put("appointmentTime", appointment.getAppointmentTime());
        extra.put("status", appointment.getStatus());
        extra.put("patientName", patient == null ? null : patient.getNickname());
        extra.put("patientContact", patient == null ? null : patient.getContact());
        extra.put("doctorName", doctor == null ? null : doctor.getNickname());
        extra.put("doctorContact", doctor == null ? null : doctor.getContact());
        extra.put("symptomDescription", appointment.getSymptomDescription());
        extra.put("remark", appointment.getRemark());
        extra.put("doctorResponse", appointment.getDoctorResponse());
        return extra;
    }

    private ChatSessionDTO buildSessionDTO(ChatSession session, Long viewerId) {
        Set<Long> userIds = new HashSet<>();
        userIds.add(session.getPatientId());
        userIds.add(session.getDoctorId());
        Map<Long, User> userMap = loadUsers(userIds);
        return buildSessionDTO(session, viewerId, userMap);
    }

    private ChatSessionDTO buildSessionDTO(ChatSession session, Long viewerId, Map<Long, User> userMap) {
        ChatSessionDTO dto = new ChatSessionDTO();
        dto.setSessionId(session.getId());
        dto.setPatientId(session.getPatientId());
        dto.setDoctorId(session.getDoctorId());
        dto.setLastMessagePreview(session.getLastMessagePreview());
        dto.setLastMessageType(session.getLastMessageType());
        dto.setLastMessageFrom(session.getLastMessageFrom());
        dto.setLastMessageTime(session.getLastMessageTime());

        User patient = userMap.get(session.getPatientId());
        if (patient != null) {
            dto.setPatientName(patient.getNickname());
            dto.setPatientAvatar(patient.getAvatar());
        }
        User doctor = userMap.get(session.getDoctorId());
        if (doctor != null) {
            dto.setDoctorName(doctor.getNickname());
            dto.setDoctorAvatar(doctor.getAvatar());
        }

        boolean viewerIsDoctor = Objects.equals(session.getDoctorId(), viewerId);
        dto.setTargetRole(viewerIsDoctor ? "patient" : "doctor");
        if (viewerIsDoctor) {
            dto.setTargetUserId(session.getPatientId());
            dto.setTargetName(dto.getPatientName());
            dto.setTargetAvatar(dto.getPatientAvatar());
            dto.setUnreadCount(session.getUnreadDoctor());
        } else {
            dto.setTargetUserId(session.getDoctorId());
            dto.setTargetName(dto.getDoctorName());
            dto.setTargetAvatar(dto.getDoctorAvatar());
            dto.setUnreadCount(session.getUnreadPatient());
        }
        return dto;
    }

    private Map<Long, User> loadUsers(Set<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(User::getId, ids);
        return userMapper.selectList(wrapper).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
    }

    private ChatMessageDTO convertToDTO(ChatMessage message) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setSessionId(message.getSessionId());
        dto.setSenderId(message.getSenderId());
        dto.setReceiverId(message.getReceiverId());
        dto.setSenderType(message.getSenderType());
        dto.setMessageType(message.getMessageType());
        dto.setSystemTag(message.getSystemTag());
        dto.setContent(message.getContent());
        dto.setReadFlag(message.getReadFlag());
        dto.setCreatedAt(message.getCreatedAt());
        if (StringUtils.hasText(message.getExtraData())) {
            dto.setExtraData(JSONObject.parseObject(message.getExtraData()));
        }
        return dto;
    }

    private ChatSession requireSession(Long sessionId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new RuntimeException("会话不存在");
        }
        return session;
    }

    private void ensureUserInSession(ChatSession session, Long userId) {
        if (!Objects.equals(session.getPatientId(), userId) && !Objects.equals(session.getDoctorId(), userId)) {
            throw new RuntimeException("无权访问此会话");
        }
    }

    private ChatSession getOrCreateRawSession(Long patientId, Long doctorId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getPatientId, patientId)
                .eq(ChatSession::getDoctorId, doctorId);
        ChatSession session = chatSessionMapper.selectOne(wrapper);
        if (session == null) {
            session = new ChatSession();
            session.setPatientId(patientId);
            session.setDoctorId(doctorId);
            session.setUnreadDoctor(0);
            session.setUnreadPatient(0);
            chatSessionMapper.insert(session);
        }
        return session;
    }

    private void refreshSessionSnapshot(ChatSession session, ChatMessage message, String senderRole) {
        session.setLastMessageId(message.getId());
        session.setLastMessagePreview(message.getContent());
        session.setLastMessageType(message.getMessageType());
        session.setLastMessageFrom(senderRole);
        session.setLastMessageTime(LocalDateTime.now());

        if ("doctor".equals(senderRole)) {
            int unreadPatient = session.getUnreadPatient() == null ? 0 : session.getUnreadPatient();
            session.setUnreadPatient(unreadPatient + 1);
            session.setUnreadDoctor(0);
        } else {
            int unreadDoctor = session.getUnreadDoctor() == null ? 0 : session.getUnreadDoctor();
            session.setUnreadDoctor(unreadDoctor + 1);
            session.setUnreadPatient(0);
        }
        chatSessionMapper.updateById(session);
    }

    private void sendSessionUpdateToParticipants(ChatSession session) {
        ChatSessionDTO patientView = buildSessionDTO(session, session.getPatientId());
        ChatSessionDTO doctorView = buildSessionDTO(session, session.getDoctorId());
        sessionManager.sendSessionUpdate(session.getPatientId(), patientView);
        sessionManager.sendSessionUpdate(session.getDoctorId(), doctorView);
    }
}

