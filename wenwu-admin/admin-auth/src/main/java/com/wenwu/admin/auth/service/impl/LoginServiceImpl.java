package com.wenwu.admin.auth.service.impl;

import com.wenwu.admin.auth.model.dto.LoginRequest;
import com.wenwu.admin.auth.model.dto.LoginResponse;
import com.wenwu.admin.auth.model.entity.UserEntity;
import com.wenwu.admin.auth.repository.UserRepository;
import com.wenwu.admin.auth.service.LoginService;
import com.wenwu.admin.auth.service.TokenService;
import com.wenwu.admin.common.exception.AuthenticationException;
import com.wenwu.admin.common.exception.BizException;
import com.wenwu.admin.common.model.vo.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final String LOGIN_FAIL_PREFIX = "login:fail:user:";
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    @Override
    public LoginResponse login(LoginRequest request, String ip) {
        // 1. 校验验证码
        String captchaKey = CAPTCHA_PREFIX + request.getCaptchaUuid();
        String storedCaptcha = redisTemplate.opsForValue().get(captchaKey);
        if (storedCaptcha == null || !storedCaptcha.equalsIgnoreCase(request.getCaptcha())) {
            throw new BizException("验证码错误或已过期");
        }
        redisTemplate.delete(captchaKey);

        // 2. 查找用户
        UserEntity user = userRepository
                .findByUsernameAndDeleted(request.getUsername(), 0)
                .orElseThrow(() -> new BizException("用户名或密码错误"));

        // 3. 检查账号是否被锁定
        if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
            long minutes = java.time.Duration.between(
                    LocalDateTime.now(), user.getLockTime()).toMinutes();
            throw new BizException("账号已锁定，请于 " + minutes + " 分钟后重试");
        }

        // 4. 校验密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            handleFailedLogin(user);
            throw new BizException("用户名或密码错误");
        }

        // 5. 检查账号状态
        if (user.getStatus() != 1) {
            throw new BizException("账号已被禁用，请联系超级管理员");
        }

        // 6. 登录成功：重置失败次数
        userRepository.resetLoginFailCount(user.getId(), ip, LocalDateTime.now());

        // 7. 生成 Token
        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());

        String accessToken = tokenService.generateAccessToken(loginUser);
        String refreshToken = tokenService.generateRefreshToken(loginUser);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(tokenService.getAccessTokenExpiration())
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .realName(user.getRealName())
                        .build())
                .build();
    }

    @Override
    public void logout(String token) {
        tokenService.addToBlacklist(token);
        log.info("用户登出，Token 已加入黑名单");
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (!tokenService.validateToken(refreshToken)) {
            throw new AuthenticationException("Refresh Token 无效或已过期");
        }

        LoginUser loginUser = tokenService.parseToken(refreshToken);

        // 重新查询最新的用户信息
        UserEntity user = userRepository.findById(loginUser.getId())
                .orElseThrow(() -> new AuthenticationException("用户不存在"));

        LoginUser refreshedUser = new LoginUser();
        refreshedUser.setId(user.getId());
        refreshedUser.setUsername(user.getUsername());

        String newAccessToken = tokenService.generateAccessToken(refreshedUser);
        String newRefreshToken = tokenService.generateRefreshToken(refreshedUser);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(tokenService.getAccessTokenExpiration())
                .build();
    }

    private void handleFailedLogin(UserEntity user) {
        int failCount = user.getLoginFailCount() == null ? 0 : user.getLoginFailCount();
        failCount++;

        if (failCount >= MAX_LOGIN_ATTEMPTS) {
            LocalDateTime lockTime = LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES);
            userRepository.updateLoginFailCount(user.getId(), failCount, lockTime);
            log.warn("用户 {} 登录失败已达 {} 次，已锁定至 {}",
                    user.getUsername(), MAX_LOGIN_ATTEMPTS, lockTime);
        } else {
            userRepository.updateLoginFailCount(
                    user.getId(), failCount, null);
        }
    }
}
