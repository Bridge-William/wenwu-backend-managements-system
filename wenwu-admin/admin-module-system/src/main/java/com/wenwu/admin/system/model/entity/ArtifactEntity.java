package com.wenwu.admin.system.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "art_artifact")
public class ArtifactEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "artifact_code", length = 50)
    private String artifactCode;

    @Column(length = 50)
    private String category;

    @Column(length = 100)
    private String material;

    @Column(name = "dynasty_id")
    private Long dynastyId;

    @Column(name = "era_detail", length = 100)
    private String eraDetail;

    @Column(name = "length_cm", precision = 10, scale = 2)
    private BigDecimal lengthCm;

    @Column(name = "width_cm", precision = 10, scale = 2)
    private BigDecimal widthCm;

    @Column(name = "height_cm", precision = 10, scale = 2)
    private BigDecimal heightCm;

    @Column(name = "diameter_cm", precision = 10, scale = 2)
    private BigDecimal diameterCm;

    @Column(name = "weight_g", precision = 10, scale = 2)
    private BigDecimal weightG;

    @Column(length = 200)
    private String technique;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "museum_id")
    private Long museumId;

    @Column(name = "artist_id")
    private Long artistId;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(nullable = false, length = 20)
    private String status = "draft";

    @Version
    private Integer version = 1;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Integer deleted = 0;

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