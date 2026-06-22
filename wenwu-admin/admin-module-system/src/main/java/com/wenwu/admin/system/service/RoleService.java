package com.wenwu.admin.system.service;

import com.wenwu.admin.auth.model.entity.PermissionEntity;
import com.wenwu.admin.auth.model.entity.RoleEntity;
import com.wenwu.admin.auth.model.entity.RolePermissionEntity;
import com.wenwu.admin.auth.repository.PermissionRepository;
import com.wenwu.admin.auth.repository.RolePermissionRepository;
import com.wenwu.admin.auth.repository.RoleRepository;
import com.wenwu.admin.common.aop.OperationLog;
import com.wenwu.admin.common.enums.OperationType;
import com.wenwu.admin.common.exception.BizException;
import com.wenwu.admin.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final StringRedisTemplate redisTemplate;

    public List<RoleEntity> listRoles() {
        return roleRepository.findAll();
    }

    public RoleEntity getRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("角色不存在"));
    }

    public List<PermissionEntity> listPermissions() {
        return permissionRepository.findAll();
    }

    @OperationLog(value = "更新角色权限", type = OperationType.UPDATE)
    public void updateRolePermissions(Long roleId, List<Long> permissionIds) {
        roleRepository.findById(roleId)
                .orElseThrow(() -> new NotFoundException("角色不存在"));
        rolePermissionRepository.deleteByRoleId(roleId);
        for (Long pid : permissionIds) {
            RolePermissionEntity rp = new RolePermissionEntity();
            rp.setRoleId(roleId);
            rp.setPermissionId(pid);
            rolePermissionRepository.save(rp);
        }
        // 清除权限缓存
        Set<String> keys = redisTemplate.keys("permissions:user:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        log.info("已更新角色权限: roleId={}, 权限数={}", roleId, permissionIds.size());
    }

    @OperationLog(value = "新增角色", type = OperationType.CREATE)
    public RoleEntity createRole(String name, String code, String description) {
        if (roleRepository.findByRoleCode(code).isPresent()) {
            throw new BizException("角色编码已存在");
        }
        RoleEntity role = new RoleEntity();
        role.setRoleName(name);
        role.setRoleCode(code);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    @OperationLog(value = "删除角色", type = OperationType.DELETE)
    public void deleteRole(Long id) {
        rolePermissionRepository.deleteByRoleId(id);
        roleRepository.deleteById(id);
        log.info("删除角色: id={}", id);
    }
}
