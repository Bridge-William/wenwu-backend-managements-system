package com.wenwu.admin.common.context;

import com.wenwu.admin.common.model.vo.LoginUser;

/**
 * 当前登录用户上下文（ThreadLocal）
 * 在 JwtAuthenticationFilter 中注入，请求结束时清除
 */
public class CurrentUserHolder {
    private static final ThreadLocal<LoginUser> TL = new ThreadLocal<>();

    public static void set(LoginUser user) {
        TL.set(user);
    }

    public static LoginUser get() {
        return TL.get();
    }

    public static Long getUserId() {
        LoginUser user = TL.get();
        return user != null ? user.getId() : null;
    }

    public static String getUsername() {
        LoginUser user = TL.get();
        return user != null ? user.getUsername() : null;
    }

    public static String getRoleCode() {
        LoginUser user = TL.get();
        return user != null ? user.getRoleCode() : null;
    }

    public static void clear() {
        TL.remove();
    }
}
