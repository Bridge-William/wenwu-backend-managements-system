package com.wenwu.admin.system.service;

import com.wenwu.admin.auth.model.entity.UserEntity;
import com.wenwu.admin.common.model.dto.PageResult;

import java.util.Map;

public interface UserService {
    PageResult<Map<String, Object>> list(String keyword, String role, Integer status, int page, int size);
    Map<String, Object> detail(Long id);
    Long create(String username, String password, String realName, String email, Long roleId);
    void update(Long id, String realName, String email, Long roleId, Integer status);
    void delete(Long id);
    void resetPassword(Long id, String newPassword);
}
