package com.travel.agent.controller;

import com.travel.agent.common.Result;
import com.travel.agent.dto.auth.LoginRequest;
import com.travel.agent.dto.auth.LoginResponse;
import com.travel.agent.dto.auth.RegisterRequest;
import com.travel.agent.dto.auth.UserInfo;
import com.travel.agent.service.AuthService;
import com.travel.agent.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<UserInfo> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求: username={}", request.getUsername());
        UserInfo userInfo = authService.register(request);
        return Result.success(userInfo);
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求: username={}", request.getUsername());
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }

    @GetMapping("/me")
    public Result<UserInfo> getCurrentUser(HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = jwtUtil.getUserId(token);
        UserInfo userInfo = authService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        throw new IllegalArgumentException("无效的认证令牌");
    }
}
