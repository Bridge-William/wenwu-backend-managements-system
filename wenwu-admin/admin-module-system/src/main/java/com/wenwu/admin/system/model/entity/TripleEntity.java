package com.wenwu.admin.system.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "kg_triple")
public class TripleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subject_entity_id", nullable = false)
    private Long subjectEntityId;

    @Column(name = "subject_type", nullable = false, length = 50)
    private String subjectType;

    @Column(name = "predicate_code", nullable = false, length = 50)
    private String predicateCode;

    @Column(name = "object_entity_id")
    private Long objectEntityId;

    @Column(name = "object_entity_type", length = 50)
    private String objectEntityType;

    @Column(name = "object_literal_value", length = 500)
    private String objectLiteralValue;

    @Column(name = "object_type", nullable = false, length = 20)
    private String objectType = "entity";

    @Column(name = "artifact_id")
    private Long artifactId;

    @Column(name = "sync_status", length = 20)
    private String syncStatus = "pending";

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
