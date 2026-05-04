package com.travel.agent.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.agent.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class ApiKeyAuthInterceptor implements HandlerInterceptor {

    @Value("${travel-agent.api.key:}")
    private String apiKey;

    @Value("${travel-agent.api.header-name:X-API-Key}")
    private String headerName;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (isExcludedPath(request.getRequestURI())) {
            return true;
        }

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("API Key未配置，跳过认证(仅开发环境允许)");
            return true;
        }

        String requestKey = request.getHeader(headerName);
        if (requestKey == null || !requestKey.equals(apiKey)) {
            log.warn("API Key认证失败 - IP: {}, Path: {}", 
                    getClientIp(request), request.getRequestURI());
            
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            Result<Void> errorResult = Result.error(401, "无效的API Key");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
            return false;
        }

        log.debug("API Key认证通过 - IP: {}", getClientIp(request));
        return true;
    }

    private boolean isExcludedPath(String uri) {
        return uri.equals("/travel/health") 
                || uri.contains("/actuator")
                || uri.endsWith(".html")
                || uri.startsWith("/static/")
                || uri.startsWith("/assets/");
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isBlank()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
