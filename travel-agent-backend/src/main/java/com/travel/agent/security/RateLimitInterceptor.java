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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Value("${travel-agent.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${travel-agent.rate_limit.max-requests:10}")
    private int maxRequests;

    @Value("${travel-agent.rate_limit.window-seconds:60}")
    private int windowSeconds;

    private final Map<String, RateLimitEntry> requestCounts = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!enabled || isExcludedPath(request.getRequestURI())) {
            return true;
        }

        String clientKey = getClientKey(request);
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - (windowSeconds * 1000L);

        requestCounts.entrySet().removeIf(entry -> 
                entry.getValue().getTimestamp() < windowStart);

        RateLimitEntry entry = requestCounts.computeIfAbsent(clientKey, 
                k -> new RateLimitEntry(currentTime));

        if (entry.getTimestamp() < windowStart) {
            entry.reset(currentTime);
        }

        int currentCount = entry.incrementAndGet();

        response.setHeader("X-RateLimit-Limit", String.valueOf(maxRequests));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, maxRequests - currentCount)));
        response.setHeader("X-RateLimit-Reset", String.valueOf((entry.getTimestamp() + windowSeconds * 1000L) / 1000));

        if (currentCount > maxRequests) {
            log.warn("请求限流触发 - IP: {}, Path: {}, 当前次数: {}", 
                    getClientIp(request), request.getRequestURI(), currentCount);
            
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            Result<Void> errorResult = Result.error(429, 
                    "请求过于频繁，请" + windowSeconds + "秒后重试");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
            return false;
        }

        return true;
    }

    private boolean isExcludedPath(String uri) {
        return uri.equals("/travel/health") 
                || uri.equals("/travel/destinations")
                || uri.contains("/actuator");
    }

    private String getClientKey(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        String ip = (xfHeader != null && !xfHeader.isBlank()) ? xfHeader.split(",")[0].trim() : request.getRemoteAddr();
        return ip + ":" + request.getRequestURI();
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isBlank()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static class RateLimitEntry {
        private final AtomicInteger count = new AtomicInteger(0);
        private volatile long timestamp;

        RateLimitEntry(long timestamp) {
            this.timestamp = timestamp;
        }

        int incrementAndGet() {
            return count.incrementAndGet();
        }

        void reset(long timestamp) {
            this.count.set(0);
            this.timestamp = timestamp;
        }

        long getTimestamp() {
            return timestamp;
        }
    }
}
