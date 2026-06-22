package com.wenwu.admin.system.service.impl;

import com.wenwu.admin.auth.model.entity.RoleEntity;
import com.wenwu.admin.auth.model.entity.UserEntity;
import com.wenwu.admin.auth.model.entity.UserRoleEntity;
import com.wenwu.admin.auth.repository.RoleRepository;
import com.wenwu.admin.auth.repository.UserRepository;
import com.wenwu.admin.auth.repository.UserRoleRepository;
import com.wenwu.admin.common.aop.OperationLog;
import com.wenwu.admin.common.enums.OperationType;
import com.wenwu.admin.common.exception.BizException;
import com.wenwu.admin.common.exception.NotFoundException;
import com.wenwu.admin.common.model.dto.PageResult;
import com.wenwu.admin.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Map<String, Object>> list(String keyword, String role, Integer status, int page, int size) {
        // 简化：查询所有用户
        var pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserEntity> p = userRepository.findAll(pageable);

        List<Map<String, Object>> list = p.getContent().stream().map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("realName", u.getRealName());
            m.put("email", u.getEmail());
            m.put("status", u.getStatus());
            m.put("lastLoginTime", u.getLastLoginTime());
            m.put("createdAt", u.getCreatedAt());
            // 角色列表
            var roles = userRoleRepository.findByUserId(u.getId()).stream()
                    .map(ur -> roleRepository.findById(ur.getRoleId()).orElse(null))
                    .filter(Objects::nonNull)
                    .map(RoleEntity::getRoleName)
                    .collect(Collectors.joining(", "));
            m.put("roles", roles);
            return m;
        }).collect(Collectors.toList());

        return PageResult.<Map<String, Object>>builder()
                .total(p.getTotalElements()).page(page).size(size).records(list).build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> detail(Long id) {
        UserEntity u = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("用户不存在"));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("realName", u.getRealName());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("status", u.getStatus());
        var roles = userRoleRepository.findByUserId(u.getId());
        m.put("roleIds", roles.stream().map(UserRoleEntity::getRoleId).collect(Collectors.toList()));
        return m;
    }

    @Override
    @OperationLog(value = "新增用户", type = OperationType.CREATE)
    public Long create(String username, String password, String realName, String email, Long roleId) {
        if (userRepository.findByUsernameAndDeleted(username, 0).isPresent()) {
            throw new BizException("用户名已存在");
        }
        UserEntity u = new UserEntity();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setRealName(realName);
        u.setEmail(email);
        u.setStatus(1);
        userRepository.save(u);

        if (roleId != null) {
            UserRoleEntity ur = new UserRoleEntity();
            ur.setUserId(u.getId());
            ur.setRoleId(roleId);
            userRoleRepository.save(ur);
        }
        log.info("新增用户: id={}, username={}", u.getId(), username);
        return u.getId();
    }

    @Override
    @OperationLog(value = "编辑用户", type = OperationType.UPDATE)
    public void update(Long id, String realName, String email, Long roleId, Integer status) {
        UserEntity u = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("用户不存在"));
        if (realName != null) u.setRealName(realName);
        if (email != null) u.setEmail(email);
        if (status != null) u.setStatus(status);
        userRepository.save(u);

        if (roleId != null) {
            userRoleRepository.deleteByUserId(id);
            UserRoleEntity ur = new UserRoleEntity();
            ur.setUserId(id);
            ur.setRoleId(roleId);
            userRoleRepository.save(ur);
        }
    }

    @Override
    @OperationLog(value = "删除用户", type = OperationType.DELETE)
    public void delete(Long id) {
        UserEntity u = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("用户不存在"));

        // 检查是否是最后一个超级管理员
        boolean isSuperAdmin = userRoleRepository.findByUserId(id).stream()
                .map(ur -> roleRepository.findById(ur.getRoleId()).orElse(null))
                .filter(Objects::nonNull)
                .anyMatch(r -> "SUPER_ADMIN".equals(r.getRoleCode()));
        if (isSuperAdmin && userRepository.count() <= 1) {
            throw new BizException("至少保留一个超级管理员账号");
        }

        u.setDeleted(1);
        userRepository.save(u);
        userRoleRepository.deleteByUserId(id);
    }

    @Override
    @OperationLog(value = "重置密码", type = OperationType.UPDATE)
    public void resetPassword(Long id, String newPassword) {
        UserEntity u = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("用户不存在"));
        u.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(u);
    }
}
