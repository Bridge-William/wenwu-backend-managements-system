package com.wenwu.admin.auth.repository;

import com.wenwu.admin.auth.model.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByRoleCode(String roleCode);

    @Query("SELECT r.roleCode FROM RoleEntity r " +
           "JOIN UserRoleEntity ur ON r.id = ur.roleId " +
           "WHERE ur.userId = :userId")
    String findRoleCodeByUserId(Long userId);
}
