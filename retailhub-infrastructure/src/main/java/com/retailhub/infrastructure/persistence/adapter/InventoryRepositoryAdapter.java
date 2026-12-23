
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.infrastructure.persistence.entity.InventoryJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.InventoryMapper;
import com.retailhub.infrastructure.persistence.repository.InventoryJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public class InventoryRepositoryAdapter implements InventoryRepository {

    private final InventoryJpaRepository jpaRepository;
    private final InventoryMapper mapper;

    public InventoryRepositoryAdapter(
            InventoryJpaRepository jpaRepository,
            InventoryMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Inventory save(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory must not be null");
        }

        if (!inventory.isPersisted()) {
            InventoryJpaEntity entity = mapper.toJpaEntity(inventory);

            InventoryJpaEntity savedEntity =
                    jpaRepository.saveAndFlush(entity);

            return mapper.toDomain(savedEntity);
        }

        InventoryJpaEntity existingEntity = jpaRepository.findById(
                inventory.getId()
        ).orElseThrow(() ->
                new EntityNotFoundException(
                        "Inventory not found: " + inventory.getId()
                )
        );

        if (!inventory.getVersion().equals(existingEntity.getVersion())) {
            throw new OptimisticLockingFailureException(
                    "Inventory was modified by another transaction. "
                            + "Inventory ID: " + inventory.getId()
            );
        }

        mapper.updateJpaEntity(inventory, existingEntity);

        InventoryJpaEntity savedEntity =
                jpaRepository.saveAndFlush(existingEntity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Inventory> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Inventory> findByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    ) {
        return jpaRepository
                .findByProductIdAndWarehouseId(productId, warehouseId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    ) {
        return jpaRepository.existsByProductIdAndWarehouseId(
                productId,
                warehouseId
        );
    }
}
