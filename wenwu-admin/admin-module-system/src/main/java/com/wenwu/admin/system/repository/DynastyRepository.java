package com.wenwu.admin.system.repository;

import com.wenwu.admin.system.model.entity.DynastyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DynastyRepository extends JpaRepository<DynastyEntity, Long> {
    Optional<DynastyEntity> findById(Long id);
}
