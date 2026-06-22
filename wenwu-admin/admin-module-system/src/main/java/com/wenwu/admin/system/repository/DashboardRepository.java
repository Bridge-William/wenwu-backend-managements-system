package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.ArtifactEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public interface DashboardRepository extends JpaRepository<ArtifactEntity, Long> {

    @Query("SELECT COUNT(a) FROM ArtifactEntity a WHERE a.deleted = 0")
    long countTotalArtifacts();

    @Query("SELECT COUNT(a) FROM ArtifactEntity a " +
           "WHERE a.deleted = 0 AND a.createdAt >= :since")
    long countArtifactsSince(LocalDateTime since);

    @Query("SELECT a.category as name, COUNT(a) as value FROM ArtifactEntity a " +
           "WHERE a.deleted = 0 AND a.category IS NOT NULL " +
           "GROUP BY a.category ORDER BY COUNT(a) DESC")
    List<Map<String, Object>> countByCategory();

    @Query("SELECT a.status as name, COUNT(a) as value FROM ArtifactEntity a " +
           "WHERE a.deleted = 0 " +
           "GROUP BY a.status")
    List<Map<String, Object>> countByStatus();

    @Query("SELECT FUNCTION('DATE_FORMAT', a.createdAt, '%Y-%m') as month, " +
           "COUNT(a) as value FROM ArtifactEntity a " +
           "WHERE a.deleted = 0 AND a.createdAt >= :since " +
           "GROUP BY FUNCTION('DATE_FORMAT', a.createdAt, '%Y-%m') " +
           "ORDER BY month")
    List<Map<String, Object>> countByMonth(LocalDateTime since);
}
