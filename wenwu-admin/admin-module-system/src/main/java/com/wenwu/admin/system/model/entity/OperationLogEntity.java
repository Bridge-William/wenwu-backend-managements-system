package com.wenwu.admin.system.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "log_operation")
public class OperationLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operator_name", length = 50)
    private String operatorName;

    @Column(name = "operation_type", nullable = false, length = 30)
    private String operationType;

    @Column(name = "target_type", length = 50)
    private String targetType;

    @Column(name = "target_name", length = 200)
    private String targetName;

    @Column(length = 10)
    private String result;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
