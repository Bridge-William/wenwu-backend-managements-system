package com.wenwu.admin.auth.aspect;

import com.wenwu.admin.auth.annotation.RequirePermission;
import com.wenwu.admin.auth.repository.PermissionRepository;
import com.wenwu.admin.auth.repository.RoleRepository;
import com.wenwu.admin.common.context.CurrentUserHolder;
import com.wenwu.admin.common.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 权限校验 AOP 切面
 * 同时拦截类级别 (@within) 和方法级别 (@annotation) 的 @RequirePermission
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionCheckAspect {

    private final StringRedisTemplate redisTemplate;
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    private static final String PERMISSION_CACHE_PREFIX = "permissions:user:";
    private static final String ROLE_CACHE_PREFIX = "role:user:";
    private static final long CACHE_TTL_MINUTES = 10;

    @Around("@within(requirePermission) || @annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint point,
                                  RequirePermission requirePermission) throws Throwable {

        String required = requirePermission.value();
        if (!StringUtils.hasText(required)) {
            return point.proceed();
        }

        Long userId = CurrentUserHolder.getUserId();
        if (userId == null) {
            throw new ForbiddenException("未登录，无法校验权限");
        }

        // 超级管理员直接放行
        if (isSuperAdmin(userId)) {
            return point.proceed();
        }

        // 从缓存获取用户权限
        String cacheKey = PERMISSION_CACHE_PREFIX + userId;
        Set<String> permissions = redisTemplate.opsForSet().members(cacheKey);

        if (permissions == null || permissions.isEmpty()) {
            // 缓存未命中，查数据库
            permissions = permissionRepository.findPermissionCodesByUserId(userId);
            if (permissions != null && !permissions.isEmpty()) {
                redisTemplate.opsForSet().add(
                        cacheKey, permissions.toArray(new String[0]));
                redisTemplate.expire(cacheKey, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
            }
        }

        if (permissions == null || !permissions.contains(required)) {
            log.warn("用户 {} 尝试越权操作，缺少权限: {}", userId, required);
            throw new ForbiddenException("无操作权限：" + required);
        }

        return point.proceed();
    }

    private boolean isSuperAdmin(Long userId) {
        String cacheKey = ROLE_CACHE_PREFIX + userId;
        String roleCode = redisTemplate.opsForValue().get(cacheKey);
        if (roleCode == null) {
            roleCode = roleRepository.findRoleCodeByUserId(userId);
            if (roleCode != null) {
                redisTemplate.opsForValue().set(
                        cacheKey, roleCode, 1, TimeUnit.HOURS);
            }
        }
        return "SUPER_ADMIN".equals(roleCode);
    }
}
