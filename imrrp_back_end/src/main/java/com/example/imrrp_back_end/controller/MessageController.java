package com.example.imrrp_back_end.controller;

import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.dto.ChatMessageDTO;
import com.example.imrrp_back_end.dto.ChatSessionDTO;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.dto.PatientContextDTO;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.service.ChatService;
import com.example.imrrp_back_end.service.UserService;
import com.example.imrrp_back_end.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 医患消息中心
 * @author YMJ
 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final ChatService chatService;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @PostMapping("/session")
    public Result<ChatSessionDTO> createSession(@Valid @RequestBody CreateSessionRequest requestBody,
                                                HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return Result.fail("用户不存在");
        }

        Long patientId = requestBody.getPatientId();
        Long doctorId = requestBody.getDoctorId();

        if ("patient".equals(currentUser.getUserType())) {
            if (doctorId == null) {
                return Result.fail("请选择要联系的医生");
            }
            patientId = currentUserId;
        } else {
            if (patientId == null) {
                return Result.fail("缺少患者信息");
            }
            doctorId = currentUserId;
        }

        ChatSessionDTO sessionDTO = chatService.getOrCreateSession(patientId, doctorId, currentUserId);
        return Result.success(sessionDTO);
    }

    @GetMapping("/sessions")
    public Result<PageResult<ChatSessionDTO>> listSessions(@RequestParam(defaultValue = "1") Integer page,
                                                           @RequestParam(defaultValue = "10") Integer size,
                                                           HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return Result.fail("用户不存在");
        }
        PageResult<ChatSessionDTO> result = chatService.listSessions(currentUserId, currentUser.getUserType(), page, size);
        return Result.success(result);
    }

    @GetMapping("/sessions/{id}/messages")
    public Result<List<ChatMessageDTO>> getMessages(
            @PathVariable("id") Long sessionId,
            @RequestParam(required = false) Long lastId,
            @RequestParam(required = false) Integer size,
            HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        List<ChatMessageDTO> list = chatService.listMessages(sessionId, currentUserId, lastId, size);
        return Result.success(list);
    }

    @PutMapping("/sessions/{id}/read")
    public Result<String> markRead(@PathVariable("id") Long sessionId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        User currentUser = userService.getById(currentUserId);
        chatService.markSessionAsRead(sessionId, currentUserId, currentUser != null ? currentUser.getUserType() : "patient");
        return Result.success("已标记为已读", null);
    }

    @GetMapping("/sessions/{id}/context")
    public Result<PatientContextDTO> loadContext(@PathVariable("id") Long sessionId, HttpServletRequest request) {
        Long currentUserId = getCurrentUserId(request);
        if (currentUserId == null) {
            return Result.fail("未登录或登录已过期");
        }
        PatientContextDTO contextDTO = chatService.loadPatientContext(sessionId, currentUserId);
        return Result.success(contextDTO);
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null) {
            token = request.getParameter("token");
        }
        if (token == null) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    @Data
    public static class CreateSessionRequest {
        @NotNull(message = "doctorId 不能为空")
        private Long doctorId;
        private Long patientId;
    }
}

