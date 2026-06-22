package com.wenwu.admin.system.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ArtifactListItemVO {
    private Long id;
    private String name;
    private String category;
    private String dynastyName;
    private String museumName;
    private String material;
    private String thumbnailUrl;
    private String status;
    private LocalDateTime createdAt;
}
