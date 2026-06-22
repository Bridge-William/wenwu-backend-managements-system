package com.wenwu.admin.system.converter;

import com.wenwu.admin.system.model.dto.ArtifactCreateRequest;
import com.wenwu.admin.system.model.dto.ArtifactUpdateRequest;
import com.wenwu.admin.system.model.entity.ArtifactEntity;
import com.wenwu.admin.system.model.vo.ArtifactDetailVO;
import com.wenwu.admin.system.model.vo.ArtifactListItemVO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ArtifactConverter {

    public ArtifactEntity fromCreateRequest(ArtifactCreateRequest req) {
        ArtifactEntity entity = new ArtifactEntity();
        entity.setName(req.getName());
        entity.setNameEn(req.getNameEn());
        entity.setCategory(req.getCategory());
        entity.setMaterial(req.getMaterial());
        entity.setDynastyId(req.getDynastyId());
        entity.setEraDetail(req.getEraDetail());
        entity.setLengthCm(req.getLengthCm());
        entity.setWidthCm(req.getWidthCm());
        entity.setHeightCm(req.getHeightCm());
        entity.setDiameterCm(req.getDiameterCm());
        entity.setWeightG(req.getWeightG());
        entity.setTechnique(req.getTechnique());
        entity.setDescription(req.getDescription());
        entity.setMuseumId(req.getMuseumId());
        entity.setArtistId(req.getArtistId());
        entity.setSourceUrl(req.getSourceUrl());
        return entity;
    }

    public void updateEntity(ArtifactUpdateRequest req, ArtifactEntity entity) {
        if (req.getName() != null) entity.setName(req.getName());
        if (req.getNameEn() != null) entity.setNameEn(req.getNameEn());
        if (req.getCategory() != null) entity.setCategory(req.getCategory());
        if (req.getMaterial() != null) entity.setMaterial(req.getMaterial());
        if (req.getDynastyId() != null) entity.setDynastyId(req.getDynastyId());
        if (req.getEraDetail() != null) entity.setEraDetail(req.getEraDetail());
        if (req.getLengthCm() != null) entity.setLengthCm(req.getLengthCm());
        if (req.getWidthCm() != null) entity.setWidthCm(req.getWidthCm());
        if (req.getHeightCm() != null) entity.setHeightCm(req.getHeightCm());
        if (req.getDiameterCm() != null) entity.setDiameterCm(req.getDiameterCm());
        if (req.getWeightG() != null) entity.setWeightG(req.getWeightG());
        if (req.getTechnique() != null) entity.setTechnique(req.getTechnique());
        if (req.getDescription() != null) entity.setDescription(req.getDescription());
        if (req.getMuseumId() != null) entity.setMuseumId(req.getMuseumId());
        if (req.getArtistId() != null) entity.setArtistId(req.getArtistId());
        if (req.getSourceUrl() != null) entity.setSourceUrl(req.getSourceUrl());
    }

    public ArtifactListItemVO toListItemVO(ArtifactEntity entity, String museumName, String dynastyName) {
        ArtifactListItemVO vo = new ArtifactListItemVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setCategory(entity.getCategory());
        vo.setDynastyName(dynastyName);
        vo.setMuseumName(museumName);
        vo.setMaterial(entity.getMaterial());
        vo.setStatus(entity.getStatus());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    public ArtifactDetailVO toDetailVO(ArtifactEntity entity) {
        ArtifactDetailVO vo = new ArtifactDetailVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setNameEn(entity.getNameEn());
        vo.setArtifactCode(entity.getArtifactCode());
        vo.setCategory(entity.getCategory());
        vo.setMaterial(entity.getMaterial());
        vo.setDynastyId(entity.getDynastyId());
        vo.setEraDetail(entity.getEraDetail());
        vo.setLengthCm(entity.getLengthCm());
        vo.setWidthCm(entity.getWidthCm());
        vo.setHeightCm(entity.getHeightCm());
        vo.setDiameterCm(entity.getDiameterCm());
        vo.setWeightG(entity.getWeightG());
        vo.setTechnique(entity.getTechnique());
        vo.setDescription(entity.getDescription());
        vo.setMuseumId(entity.getMuseumId());
        vo.setArtistId(entity.getArtistId());
        vo.setSourceUrl(entity.getSourceUrl());
        vo.setStatus(entity.getStatus());
        vo.setVersion(entity.getVersion());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        vo.setReviewedAt(entity.getReviewedAt());
        return vo;
    }
}
