package com.example.imrrp_back_end.websocket;

import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.service.AuthService;
import com.example.imrrp_back_end.service.UserService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * WebSocket 握手拦截器，基于 token 认证
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TokenHandshakeInterceptor implements HandshakeInterceptor {

    private final AuthService authService;
    private final UserService userService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        // 【握手前校验】在建立 WebSocket 连接前，基于 token 进行身份认证
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            log.warn("【握手失败】未提供 token，拒绝建立 WebSocket 连接");
            return false;
        }
        Long userId = authService.validateToken(token);
        if (userId == null) {
            log.warn("【握手失败】token 校验失败，拒绝建立 WebSocket 连接");
            return false;
        }
        attributes.put("userId", userId);
        User user = userService.getById(userId);
        if (user != null) {
            attributes.put("userRole", user.getUserType());
            attributes.put("userName", user.getNickname());
            log.info("【握手成功】userId={} role={} nickName={}", userId, user.getUserType(), user.getNickname());
        }
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }

    private String resolveToken(ServerHttpRequest request) {
        // 【解析 token】优先从 URL 查询参数中获取，其次从 Authorization 头中获取
        MultiValueMap<String, String> params = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams();
        if (params != null) {
            List<String> tokenList = params.get("token");
            if (tokenList != null && !tokenList.isEmpty() && StringUtils.hasText(tokenList.get(0))) {
                return tokenList.get(0);
            }
        }
        if (request instanceof ServletServerHttpRequest servletRequest) {
            String authHeader = servletRequest.getServletRequest().getHeader("Authorization");
            if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                return authHeader.substring(7);
            }
        }
        return null;
    }
}

