package com.wenwu.admin.auth.repository;

import com.wenwu.admin.auth.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsernameAndDeleted(String username, Integer deleted);

    @Query("SELECT u.id FROM UserEntity u WHERE u.username = :username AND u.deleted = 0")
    Optional<Long> findIdByUsername(String username);

    @Modifying
    @Query("UPDATE UserEntity u SET u.loginFailCount = :count, u.lockTime = :lockTime WHERE u.id = :userId")
    void updateLoginFailCount(Long userId, int count, LocalDateTime lockTime);

    @Modifying
    @Query("UPDATE UserEntity u SET u.loginFailCount = 0, u.lastLoginIp = :ip, u.lastLoginTime = :time WHERE u.id = :userId")
    void resetLoginFailCount(Long userId, String ip, LocalDateTime time);
}
