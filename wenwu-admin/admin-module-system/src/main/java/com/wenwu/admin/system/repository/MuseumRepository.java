package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.MuseumEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MuseumRepository extends JpaRepository<MuseumEntity, Long> {
    Optional<MuseumEntity> findById(Long id);
}
