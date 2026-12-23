package com.retailhub.infrastructure.persistence.repository.order;

import com.retailhub.infrastructure.persistence.entity.order.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderJpaRepository
        extends JpaRepository<OrderJpaEntity, Long> {

    Optional<OrderJpaEntity> findByOrderNumber(String orderNumber);

    List<OrderJpaEntity> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}