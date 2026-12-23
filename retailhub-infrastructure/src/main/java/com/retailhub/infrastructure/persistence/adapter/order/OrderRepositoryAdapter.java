package com.retailhub.infrastructure.persistence.adapter.order;

import com.retailhub.application.port.output.repository.OrderRepository;
import com.retailhub.domain.order.Order;
import com.retailhub.infrastructure.persistence.entity.order.OrderJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.order.OrderMapper;
import com.retailhub.infrastructure.persistence.repository.order.OrderJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository jpaRepository;
    private final OrderMapper mapper;

    public OrderRepositoryAdapter(
            OrderJpaRepository jpaRepository,
            OrderMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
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

        existingEntity.update(
                order.getStatus().name(),
                order.getTotalAmount().amount(),
                order.getTotalAmount().currency().getCurrencyCode(),
                order.getNotes()
        );

        existingEntity.clearItems();

        order.getItems()
                .stream()
                .map(mapper::toJpaEntity)
                .forEach(existingEntity::addItem);

        OrderJpaEntity savedEntity = jpaRepository.saveAndFlush(existingEntity);

        return mapper.toDomain(savedEntity);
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