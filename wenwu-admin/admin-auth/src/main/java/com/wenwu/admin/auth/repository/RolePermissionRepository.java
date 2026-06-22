package com.wenwu.admin.auth.repository;

import com.wenwu.admin.auth.model.entity.RolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, Long> {
    @Transactional
    void deleteByRoleId(Long roleId);
}
