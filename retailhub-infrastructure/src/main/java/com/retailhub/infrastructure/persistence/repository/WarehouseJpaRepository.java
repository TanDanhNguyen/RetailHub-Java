package com.retailhub.infrastructure.persistence.repository;

import com.retailhub.infrastructure.persistence.entity.WarehouseJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WarehouseJpaRepository
        extends JpaRepository<WarehouseJpaEntity, Long> {

    Optional<WarehouseJpaEntity> findByCode(String code);

    boolean existsByCode(String code);
}