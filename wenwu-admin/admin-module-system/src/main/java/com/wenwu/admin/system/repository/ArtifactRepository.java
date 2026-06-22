package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.ArtifactEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArtifactRepository extends JpaRepository<ArtifactEntity, Long>,
        JpaSpecificationExecutor<ArtifactEntity> {

    Optional<ArtifactEntity> findByNameAndDeleted(String name, Integer deleted);

    @Query(value = "SELECT * FROM art_artifact a WHERE a.deleted = 0 " +
           "AND MATCH(a.name, a.description) AGAINST(:keyword IN BOOLEAN MODE)",
           countQuery = "SELECT COUNT(*) FROM art_artifact a WHERE a.deleted = 0 " +
                   "AND MATCH(a.name, a.description) AGAINST(:keyword IN BOOLEAN MODE)",
           nativeQuery = true)
    Page<ArtifactEntity> fullTextSearch(@Param("keyword") String keyword, Pageable pageable);
}
