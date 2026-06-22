package com.wenwu.admin.auth.service;

import com.wenwu.admin.auth.model.dto.LoginRequest;
import com.wenwu.admin.auth.model.dto.LoginResponse;

public interface LoginService {

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request, String ip);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 刷新 Token
     */
    LoginResponse refreshToken(String refreshToken);
}
