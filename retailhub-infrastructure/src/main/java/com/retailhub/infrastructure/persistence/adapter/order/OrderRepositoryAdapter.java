package com.retailhub.infrastructure.persistence.adapter.order;

import com.retailhub.application.port.output.repository.OrderRepository;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.infrastructure.persistence.entity.order.OrderItemJpaEntity;
import com.retailhub.infrastructure.persistence.entity.order.OrderJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.order.OrderMapper;
import com.retailhub.infrastructure.persistence.repository.order.OrderJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
@Transactional(readOnly = true)
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository jpaRepository;
    private final OrderMapper mapper;
    private final EntityManager entityManager;

    public OrderRepositoryAdapter(
            OrderJpaRepository jpaRepository,
            OrderMapper mapper,
            EntityManager entityManager
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        if (!order.isPersisted()) {
            OrderJpaEntity entity = mapper.toJpaEntity(order);
            OrderJpaEntity savedEntity = jpaRepository.saveAndFlush(entity);
            return mapper.toDomain(savedEntity);
        }

        OrderJpaEntity existingEntity = jpaRepository.findById(order.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Order not found: " + order.getId()
                ));

        // Force version increment to protect aggregate modifications,
        // including changes that only affect the child collection.
        entityManager.lock(
                existingEntity,
                LockModeType.OPTIMISTIC_FORCE_INCREMENT
        );

        existingEntity.update(
                order.getStatus().name(),
                order.getTotalAmount().amount(),
                order.getTotalAmount().currency().getCurrencyCode(),
                order.getNotes()
        );

        synchronizeItems(existingEntity, order);

        OrderJpaEntity savedEntity = jpaRepository.saveAndFlush(existingEntity);

        return mapper.toDomain(savedEntity);
    }

    private void synchronizeItems(
            OrderJpaEntity existingEntity,
            Order order
    ) {
        Map<Long, OrderItemJpaEntity> existingItems = new HashMap<>();

        for (OrderItemJpaEntity item : existingEntity.getItems()) {
            existingItems.put(item.getId(), item);
        }

        for (OrderItem domainItem : order.getItems()) {
            Long itemId = domainItem.getId();

            if (itemId == null) {
                existingEntity.addItem(mapper.toJpaEntity(domainItem));
                continue;
            }

            OrderItemJpaEntity existingItem = existingItems.remove(itemId);

            if (existingItem == null) {
                throw new IllegalArgumentException(
                        "Order item does not belong to order: " + itemId
                );
            }

            existingItem.update(
                    domainItem.getProductId(),
                    domainItem.getSku(),
                    domainItem.getProductName(),
                    domainItem.getUnitPrice().amount(),
                    domainItem.getUnitPrice().currency().getCurrencyCode(),
                    domainItem.getQuantity()
            );
        }

        // Remaining entities were removed from the Domain aggregate.
        existingItems.values().forEach(existingEntity::removeItem);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Order> findByOrderNumber(String orderNumber) {
        return jpaRepository.findByOrderNumber(orderNumber)
                .map(mapper::toDomain);
    }

    @Override
    public List<Order> findByCustomerId(Long customerId) {
        return jpaRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
