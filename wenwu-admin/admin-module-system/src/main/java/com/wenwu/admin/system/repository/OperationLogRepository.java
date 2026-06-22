package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.OperationLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLogEntity, Long> {

    List<OperationLogEntity> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);
}
