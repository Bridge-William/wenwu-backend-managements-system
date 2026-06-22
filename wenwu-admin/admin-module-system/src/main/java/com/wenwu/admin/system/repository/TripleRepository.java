package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.TripleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripleRepository extends JpaRepository<TripleEntity, Long> {
    List<TripleEntity> findByArtifactIdOrderByCreatedAtAsc(Long artifactId);

    void deleteByArtifactId(Long artifactId);
}
