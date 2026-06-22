package com.wenwu.admin.system.model.dto;

import lombok.Data;

@Data
public class ArtifactQueryRequest {
    private String keyword;
    private String category;
    private Long dynastyId;
    private Long museumId;
    private String status;
    private int page = 1;
    private int size = 20;
}
