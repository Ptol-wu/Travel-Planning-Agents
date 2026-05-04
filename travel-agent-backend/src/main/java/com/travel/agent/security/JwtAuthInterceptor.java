package com.travel.agent.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.agent.common.Result;
import com.travel.agent.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String servletPath = request.getServletPath();

        if (isExcludedPath(servletPath)) {
            return true;
        }

        String token = extractToken(request);
        if (token == null || !jwtUtil.validateToken(token)) {
            log.warn("JWT认证失败 - Path: {}", servletPath);
            sendUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }

        Long userId = jwtUtil.getUserId(token);
        request.setAttribute("currentUserId", userId);
        request.setAttribute("currentUsername", jwtUtil.getUsername(token));

        log.debug("JWT认证通过 - userId: {}, path: {}", userId, servletPath);
        return true;
    }

    private boolean isExcludedPath(String servletPath) {
        return servletPath.equals("/auth/register")
                || servletPath.equals("/auth/login")
                || servletPath.equals("/travel/health")
                || servletPath.contains("/actuator")
                || servletPath.startsWith("/static/");
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        String queryToken = request.getParameter("token");
        if (queryToken != null && !queryToken.isBlank()) {
            return queryToken;
        }
        return null;
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        Result<Void> errorResult = Result.error(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(errorResult));
    }
}
