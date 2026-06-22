package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.ArtifactImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtifactImageRepository extends JpaRepository<ArtifactImageEntity, Long> {

    List<ArtifactImageEntity> findByArtifactIdOrderBySortOrder(Long artifactId);

    void deleteByArtifactId(Long artifactId);
}
