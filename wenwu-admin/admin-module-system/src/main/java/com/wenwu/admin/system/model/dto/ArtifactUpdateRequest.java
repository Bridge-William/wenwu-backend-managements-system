package com.wenwu.admin.system.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ArtifactUpdateRequest {
    private String name;
    private String nameEn;
    private String category;
    private String material;
    private Long dynastyId;
    private String eraDetail;
    private BigDecimal lengthCm;
    private BigDecimal widthCm;
    private BigDecimal heightCm;
    private BigDecimal diameterCm;
    private BigDecimal weightG;
    private String technique;
    private String description;
    private Long museumId;
    private Long artistId;
    private String sourceUrl;

    @NotNull(message = "版本号不能为空，请刷新后重试")
    private Integer version;

    private List<MultipartFile> newImages;
    private List<Long> deleteImageIds;
}
