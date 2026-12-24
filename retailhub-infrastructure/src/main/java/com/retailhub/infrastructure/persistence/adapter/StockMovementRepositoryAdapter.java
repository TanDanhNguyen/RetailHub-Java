package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.domain.entity.StockMovement;

import com.retailhub.infrastructure.persistence.mapper.StockMovementMapper;
import com.retailhub.infrastructure.persistence.repository.StockMovementJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class StockMovementRepositoryAdapter implements StockMovementRepository {

    private final StockMovementJpaRepository jpaRepository;
    private final StockMovementMapper mapper;

    public StockMovementRepositoryAdapter(
            StockMovementJpaRepository jpaRepository,
            StockMovementMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public StockMovement save(StockMovement stockMovement) {
        if (stockMovement.isPersisted()) {
            throw new IllegalArgumentException(
                    "Stock movements are immutable and cannot be updated"
            );
        }

        var saved = jpaRepository.saveAndFlush(
                mapper.toEntity(stockMovement)
        );
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StockMovement> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovement> findByProductId(Long productId) {
        return jpaRepository
                .findAllByProductIdOrderByOccurredAtDesc(productId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovement> findByWarehouseId(Long warehouseId) {
        return jpaRepository
                .findAllByWarehouseIdOrderByOccurredAtDesc(warehouseId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}