package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.infrastructure.persistence.entity.WarehouseJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.WarehouseMapper;
import com.retailhub.infrastructure.persistence.repository.WarehouseJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class WarehouseRepositoryAdapter implements WarehouseRepository {

    private final WarehouseJpaRepository jpaRepository;
    private final WarehouseMapper mapper;

    public WarehouseRepositoryAdapter(
            WarehouseJpaRepository jpaRepository,
            WarehouseMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Warehouse save(Warehouse warehouse) {
        if (warehouse == null) {
            throw new IllegalArgumentException(
                    "Warehouse must not be null"
            );
        }

        WarehouseJpaEntity entity;

        if (warehouse.isPersisted()) {
            entity = jpaRepository.findById(warehouse.getId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Warehouse not found: " + warehouse.getId()
                    ));

            mapper.updateJpaEntity(warehouse, entity);
        } else {
            entity = mapper.toJpaEntity(warehouse);
        }

        WarehouseJpaEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Warehouse> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Warehouse> findByCode(String code) {
        return jpaRepository.findByCode(code)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return jpaRepository.existsByCode(code);
    }
}