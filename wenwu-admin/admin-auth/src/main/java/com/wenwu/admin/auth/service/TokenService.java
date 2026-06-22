package com.wenwu.admin.auth.service;

import com.wenwu.admin.common.model.vo.LoginUser;

public interface TokenService {

    /**
     * 生成 Access Token
     */
    String generateAccessToken(LoginUser loginUser);

    /**
     * 生成 Refresh Token
     */
    String generateRefreshToken(LoginUser loginUser);

    /**
     * 从 Token 中解析用户信息
     */
    LoginUser parseToken(String token);

    /**
     * 校验 Token 是否有效
     */
    boolean validateToken(String token);

    /**
     * 将 Token 加入黑名单（登出时调用）
     */
    void addToBlacklist(String token);

    /**
     * 是否在黑名单中
     */
    boolean isBlacklisted(String token);

    /**
     * 获取 Access Token 过期时间（毫秒）
     */
    long getAccessTokenExpiration();
}
