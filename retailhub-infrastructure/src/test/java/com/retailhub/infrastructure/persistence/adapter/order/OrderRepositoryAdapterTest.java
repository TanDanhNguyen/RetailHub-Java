
package com.retailhub.infrastructure.persistence.adapter.order;

import com.retailhub.domain.valueobject.Money;
import com.retailhub.domain.order.Order;
import com.retailhub.domain.order.OrderItem;
import com.retailhub.domain.order.OrderStatus;
import com.retailhub.infrastructure.persistence.entity.order.OrderItemJpaEntity;
import com.retailhub.infrastructure.persistence.entity.order.OrderJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.order.OrderMapper;
import com.retailhub.infrastructure.persistence.repository.order.OrderJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryAdapterTest {

    @Mock
    private OrderJpaRepository jpaRepository;

    @Mock
    private OrderMapper mapper;

    @InjectMocks
    private OrderRepositoryAdapter adapter;

    @Mock
    private EntityManager entityManager;

    @Test
    void shouldSaveNewOrder() {
        Order order = createOrder();
        OrderJpaEntity entity = mock(OrderJpaEntity.class);
        Order savedOrder = createPersistedOrder(1L);

        when(mapper.toJpaEntity(order)).thenReturn(entity);
        when(jpaRepository.saveAndFlush(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(savedOrder);

        Order result = adapter.save(order);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCustomerId()).isEqualTo(10L);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.DRAFT);

        verify(mapper).toJpaEntity(order);
        verify(jpaRepository).saveAndFlush(entity);
        verify(mapper).toDomain(entity);
        verify(jpaRepository, never()).findById(anyLong());
    }

    @Test
    void shouldUpdateExistingOrder() {
        // Arrange
        Order order = createPersistedOrder(1L);

        OrderJpaEntity existingEntity = mock(OrderJpaEntity.class);
        OrderItemJpaEntity newItemEntity = mock(OrderItemJpaEntity.class);

        Order savedOrder = createPersistedOrder(1L);

        when(jpaRepository.findById(1L))
                .thenReturn(Optional.of(existingEntity));

        when(existingEntity.getItems())
                .thenReturn(new ArrayList<>());

        when(mapper.toJpaEntity(any(OrderItem.class)))
                .thenReturn(newItemEntity);

        when(jpaRepository.saveAndFlush(existingEntity))
                .thenReturn(existingEntity);

        when(mapper.toDomain(existingEntity))
                .thenReturn(savedOrder);

        // Act
        Order result = adapter.save(order);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);

        verify(jpaRepository).findById(1L);

        verify(entityManager).lock(
                existingEntity,
                LockModeType.OPTIMISTIC_FORCE_INCREMENT
        );

        verify(existingEntity).update(
                order.getStatus().name(),
                order.getTotalAmount().amount(),
                order.getTotalAmount().currency().getCurrencyCode(),
                order.getNotes()
        );

        verify(existingEntity).addItem(newItemEntity);

        verify(jpaRepository).saveAndFlush(existingEntity);
        verify(mapper).toDomain(existingEntity);
    }

    @Test
    void shouldThrowWhenUpdatingNonExistingOrder() {
        Order order = createPersistedOrder(999L);

        when(jpaRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.save(order))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Order not found: 999");

        verify(jpaRepository).findById(999L);
        verify(jpaRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldFindOrderById() {
        OrderJpaEntity entity = mock(OrderJpaEntity.class);
        Order expected = createPersistedOrder(1L);

        when(jpaRepository.findById(1L))
                .thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(expected);

        Optional<Order> result = adapter.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);

        verify(jpaRepository).findById(1L);
        verify(mapper).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyWhenOrderDoesNotExist() {
        when(jpaRepository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<Order> result = adapter.findById(999L);

        assertThat(result).isEmpty();

        verify(mapper, never()).toDomain(any(OrderJpaEntity.class));
    }

    @Test
    void shouldFindOrderByOrderNumber() {
        OrderJpaEntity entity = mock(OrderJpaEntity.class);
        Order expected = createPersistedOrder(1L);

        when(jpaRepository.findByOrderNumber("ORD-TEST-001"))
                .thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(expected);

        Optional<Order> result =
                adapter.findByOrderNumber("ORD-TEST-001");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);

        verify(jpaRepository).findByOrderNumber("ORD-TEST-001");
        verify(mapper).toDomain(entity);
    }

    @Test
    void shouldFindOrdersByCustomerId() {
        OrderJpaEntity firstEntity = mock(OrderJpaEntity.class);
        OrderJpaEntity secondEntity = mock(OrderJpaEntity.class);

        Order firstOrder = createPersistedOrder(1L);
        Order secondOrder = createPersistedOrder(2L);

        when(jpaRepository.findByCustomerIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(firstEntity, secondEntity));
        when(mapper.toDomain(firstEntity)).thenReturn(firstOrder);
        when(mapper.toDomain(secondEntity)).thenReturn(secondOrder);

        List<Order> result = adapter.findByCustomerId(10L);

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Order::getId)
                .containsExactly(1L, 2L);

        verify(jpaRepository)
                .findByCustomerIdOrderByCreatedAtDesc(10L);
        verify(mapper).toDomain(firstEntity);
        verify(mapper).toDomain(secondEntity);
    }

    private Order createOrder() {
        Order order = Order.create(10L, "Test order", "USD");
        order.addItem(createItem());
        return order;
    }

    private Order createPersistedOrder(Long id) {
        Order order = Order.create(10L, "Test order", "USD");
        order.addItem(createItem());

        return Order.reconstitute(
                id,
                "ORD-TEST-001",
                10L,
                OrderStatus.DRAFT,
                Money.of(new BigDecimal("100.00"), "USD"),
                "Test order",
                order.getItems()
        );
    }

    private OrderItem createItem() {
        return new OrderItem(
                1L,
                "SKU-001",
                "Test Product",
                Money.of(new BigDecimal("100.00"), "USD"),
                1
        );
    }
}
