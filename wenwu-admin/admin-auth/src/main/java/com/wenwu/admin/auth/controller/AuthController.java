package com.wenwu.admin.auth.controller;

import com.wenwu.admin.auth.model.dto.LoginRequest;
import com.wenwu.admin.auth.model.dto.LoginResponse;
import com.wenwu.admin.auth.service.LoginService;
import com.wenwu.admin.common.context.CurrentUserHolder;
import com.wenwu.admin.common.model.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Tag(name = "认证管理", description = "登录、登出、Token刷新")
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginService loginService;
    private final StringRedisTemplate redisTemplate;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final long CAPTCHA_TTL_MINUTES = 5;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        String ip = getClientIp(httpRequest);
        LoginResponse response = loginService.login(request, ip);
        return Result.success(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result<Void> logout(HttpServletRequest httpRequest) {
        String token = extractToken(httpRequest);
        if (token != null) {
            loginService.logout(token);
        }
        return Result.success();
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新Token")
    public Result<LoginResponse> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null) {
            return Result.error(400, "refreshToken 不能为空");
        }
        LoginResponse response = loginService.refreshToken(refreshToken);
        return Result.success(response);
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户信息")
    public Result<Map<String, Object>> me() {
        Map<String, Object> info = new HashMap<>();
        info.put("userId", CurrentUserHolder.getUserId());
        info.put("username", CurrentUserHolder.getUsername());
        info.put("roleCode", CurrentUserHolder.getRoleCode());
        return Result.success(info);
    }

    @GetMapping("/captcha")
    @Operation(summary = "获取验证码")
    public Result<Map<String, String>> captcha() {
        String uuid = UUID.randomUUID().toString();
        String code = generateCaptchaCode();
        // 存入 Redis，5 分钟后过期
        redisTemplate.opsForValue().set(
                CAPTCHA_PREFIX + uuid, code, CAPTCHA_TTL_MINUTES, TimeUnit.MINUTES);
        Map<String, String> result = new HashMap<>();
        result.put("uuid", uuid);
        result.put("code", code);
        return Result.success(result);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String extractToken(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (bearer != null && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }

    private String generateCaptchaCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }
}
