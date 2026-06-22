package com.wenwu.admin.auth.service.impl;

import com.wenwu.admin.auth.service.TokenService;
import com.wenwu.admin.common.model.vo.LoginUser;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class TokenServiceImpl implements TokenService {

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;
    private final StringRedisTemplate redisTemplate;

    private static final String BLACKLIST_PREFIX = "token:blacklist:";

    public TokenServiceImpl(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration:7200000}") long accessExp,
            @Value("${jwt.refresh-token-expiration:604800000}") long refreshExp,
            StringRedisTemplate redisTemplate) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessExp;
        this.refreshTokenExpiration = refreshExp;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String generateAccessToken(LoginUser loginUser) {
        Date now = new Date();
        return Jwts.builder()
                .subject(loginUser.getUsername())
                .claim("userId", loginUser.getId())
                .claim("roleCode", loginUser.getRoleCode())
                .claim("permissions", loginUser.getPermissions())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenExpiration))
                .signWith(secretKey)
                .compact();
    }

    @Override
    public String generateRefreshToken(LoginUser loginUser) {
        Date now = new Date();
        return Jwts.builder()
                .subject(loginUser.getUsername())
                .claim("userId", loginUser.getId())
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + refreshTokenExpiration))
                .signWith(secretKey)
                .compact();
    }

    @Override
    @SuppressWarnings("unchecked")
    public LoginUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        LoginUser loginUser = new LoginUser();
        loginUser.setId(claims.get("userId", Long.class));
        loginUser.setUsername(claims.getSubject());
        loginUser.setRoleCode(claims.get("roleCode", String.class));

        Object perms = claims.get("permissions");
        if (perms instanceof List<?>) {
            loginUser.setPermissions((List<String>) perms);
        }

        return loginUser;
    }

    @Override
    public boolean validateToken(String token) {
        try {
            // 检查是否在黑名单中
            if (isBlacklisted(token)) {
                return false;
            }
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token 校验失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void addToBlacklist(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            long ttl = claims.getExpiration().getTime() - System.currentTimeMillis();
            if (ttl > 0) {
                redisTemplate.opsForValue().set(
                        BLACKLIST_PREFIX + token,
                        "1",
                        ttl,
                        TimeUnit.MILLISECONDS);
            }
        } catch (JwtException e) {
            log.warn("将 Token 加入黑名单时解析失败: {}", e.getMessage());
        }
    }

    @Override
    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + token));
    }

    @Override
    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }
}
