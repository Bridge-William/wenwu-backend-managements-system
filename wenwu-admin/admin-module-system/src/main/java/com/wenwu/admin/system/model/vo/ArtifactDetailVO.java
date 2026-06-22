package com.wenwu.admin.system.model.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ArtifactDetailVO {
    private Long id;
    private String name;
    private String nameEn;
    private String artifactCode;
    private String category;
    private String material;
    private Long dynastyId;
    private String dynastyName;
    private String eraDetail;
    private BigDecimal lengthCm;
    private BigDecimal widthCm;
    private BigDecimal heightCm;
    private BigDecimal diameterCm;
    private BigDecimal weightG;
    private String technique;
    private String description;
    private Long museumId;
    private String museumName;
    private Long artistId;
    private String artistName;
    private String sourceUrl;
    private String status;
    private Integer version;
    private String createdByName;
    private String reviewedByName;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> imageUrls;
    private List<Map<String, Object>> triples;
    private List<Map<String, Object>> changeHistory;
}
