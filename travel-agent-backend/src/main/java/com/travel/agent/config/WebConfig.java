package com.travel.agent.config;

import com.travel.agent.security.ApiKeyAuthInterceptor;
import com.travel.agent.security.JwtAuthInterceptor;
import com.travel.agent.security.RateLimitInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final ApiKeyAuthInterceptor apiKeyAuthInterceptor;
    private final JwtAuthInterceptor jwtAuthInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/travel/**", "/auth/**")
                .excludePathPatterns(
                        "/auth/register",
                        "/auth/login",
                        "/travel/health",
                        "/travel/destinations"
                )
                .order(1);

        registry.addInterceptor(apiKeyAuthInterceptor)
                .addPathPatterns("/travel/**")
                .excludePathPatterns("/travel/health", "/travel/destinations")
                .order(2);

        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/travel/plan/**")
                .order(3);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Type", "Cache-Control", "Authorization")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
