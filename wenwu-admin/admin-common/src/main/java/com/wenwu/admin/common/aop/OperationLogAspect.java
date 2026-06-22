package com.wenwu.admin.common.aop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wenwu.admin.common.context.CurrentUserHolder;
import com.wenwu.admin.common.enums.OperationType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "oldPassword", "newPassword", "token",
            "accessToken", "refreshToken", "secret");

    public OperationLogAspect(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint point, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 提前提取所有请求数据（主线程中执行，避免异步线程取不到上下文）
        String params = null, url = null, method = null, ip = null, ua = null;
        try {
            HttpServletRequest req = ((ServletRequestAttributes)
                    Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
            params = desensitize(extractParams(point.getArgs()));
            url = req.getRequestURI();
            method = req.getMethod();
            ip = getClientIp(req);
            ua = req.getHeader("User-Agent");
        } catch (Exception e) {
            log.warn("提取请求参数失败", e);
        }

        String errorMsg = null;
        try {
            Object result = point.proceed();
            return result;
        } catch (Exception e) {
            errorMsg = e.getMessage();
            throw e;
        } finally {
            // 异步写入日志（用 CompletableFuture 避免 @Async 自调用问题）
            final String fParams = params, fUrl = url, fMethod = method;
            final String fIp = ip, fUa = ua, fError = errorMsg;
            final Long fUserId = CurrentUserHolder.getUserId();
            final String fUsername = CurrentUserHolder.getUsername();
            final OperationType fType = operationLog.type();

            CompletableFuture.runAsync(() -> {
                try {
                    long duration = System.currentTimeMillis() - startTime;
                    jdbcTemplate.update(
                        "INSERT INTO log_operation(operator_id, operator_name, operation_type," +
                        "request_url, request_method, request_params, result, error_msg," +
                        "ip_address, user_agent, duration_ms, created_at) " +
                        "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        fUserId, fUsername, fType.name(),
                        fUrl, fMethod, fParams,
                        fError == null ? "SUCCESS" : "FAILURE", fError,
                        fIp, fUa, duration, LocalDateTime.now()
                    );
                } catch (Exception e) {
                    log.error("保存操作日志失败", e);
                }
            });
        }
    }

    private String extractParams(Object[] args) {
        if (args == null || args.length == 0) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null) continue;
            if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) continue;
            if (arg.getClass().getName().contains("MultipartFile")) continue;
            map.put("arg" + i, arg);
        }
        if (map.isEmpty()) return null;
        try { return objectMapper.writeValueAsString(map); }
        catch (Exception e) { return map.toString(); }
    }

    private String desensitize(String json) {
        if (json == null) return null;
        for (String key : SENSITIVE_KEYS) {
            json = json.replaceAll("\"" + key + "\":\"[^\"]*\"", "\"" + key + "\":\"******\"");
        }
        return json.length() > 2000 ? json.substring(0, 2000) + "..." : json;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        return ip;
    }
}
