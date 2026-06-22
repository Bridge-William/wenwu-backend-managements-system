package com.wenwu.admin.auth.repository;

import com.wenwu.admin.auth.model.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {

    @Query("SELECT p.permissionCode FROM PermissionEntity p " +
           "JOIN RolePermissionEntity rp ON p.id = rp.permissionId " +
           "JOIN UserRoleEntity ur ON rp.roleId = ur.roleId " +
           "WHERE ur.userId = :userId")
    Set<String> findPermissionCodesByUserId(Long userId);
}
