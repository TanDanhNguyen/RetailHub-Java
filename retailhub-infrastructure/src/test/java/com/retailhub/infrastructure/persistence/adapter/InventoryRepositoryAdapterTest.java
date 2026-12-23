
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.domain.entity.Inventory;
import com.retailhub.infrastructure.persistence.entity.InventoryJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.InventoryMapper;
import com.retailhub.infrastructure.persistence.repository.InventoryJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryRepositoryAdapterTest {

    @Mock
    private InventoryJpaRepository jpaRepository;

    @Mock
    private InventoryMapper mapper;

    @InjectMocks
    private InventoryRepositoryAdapter adapter;

    @Test
    void shouldSaveNewInventory() {
        Inventory inventory = new Inventory(10L, 20L, 100);
        InventoryJpaEntity entity = mock(InventoryJpaEntity.class);
        Inventory savedInventory = Inventory.reconstitute(
                1L, 10L, 20L, 100, 0L
        );

        when(mapper.toJpaEntity(inventory)).thenReturn(entity);
        when(jpaRepository.saveAndFlush(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(savedInventory);

        Inventory result = adapter.save(inventory);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getProductId()).isEqualTo(10L);
        assertThat(result.getWarehouseId()).isEqualTo(20L);
        assertThat(result.getQuantity()).isEqualTo(100);
        assertThat(result.getVersion()).isEqualTo(0L);

        verify(mapper).toJpaEntity(inventory);
        verify(jpaRepository).saveAndFlush(entity);
        verify(mapper).toDomain(entity);
        verify(jpaRepository, never()).findById(anyLong());
    }

    @Test
    void shouldUpdateExistingInventory() {
        Inventory inventory = Inventory.reconstitute(
                1L, 10L, 20L, 150, 0L
        );

        InventoryJpaEntity existingEntity =
                mock(InventoryJpaEntity.class);

        when(jpaRepository.findById(1L))
                .thenReturn(Optional.of(existingEntity));

        when(existingEntity.getVersion()).thenReturn(0L);

        when(jpaRepository.saveAndFlush(existingEntity))
                .thenReturn(existingEntity);

        when(mapper.toDomain(existingEntity))
                .thenReturn(inventory);

        Inventory result = adapter.save(inventory);

        assertThat(result.getQuantity()).isEqualTo(150);

        verify(jpaRepository).findById(1L);
        verify(mapper).updateJpaEntity(inventory, existingEntity);
        verify(jpaRepository).saveAndFlush(existingEntity);
        verify(mapper).toDomain(existingEntity);
        verify(mapper, never()).toJpaEntity(any());
    }
    @Test
    void shouldThrowWhenUpdatingNonExistingInventory() {
        Inventory inventory = Inventory.reconstitute(
                999L, 10L, 20L, 150, 0L
        );

        when(jpaRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.save(inventory))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("999");

        verify(jpaRepository).findById(999L);
        verify(jpaRepository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldFindInventoryById() {
        InventoryJpaEntity entity = mock(InventoryJpaEntity.class);
        Inventory inventory = Inventory.reconstitute(
                1L, 10L, 20L, 100,0L
        );

        when(jpaRepository.findById(1L))
                .thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(inventory);

        Optional<Inventory> result = adapter.findById(1L);

        assertThat(result).contains(inventory);
        verify(jpaRepository).findById(1L);
        verify(mapper).toDomain(entity);
    }

    @Test
    void shouldReturnEmptyWhenInventoryIdDoesNotExist() {
        when(jpaRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThat(adapter.findById(999L)).isEmpty();

        verify(jpaRepository).findById(999L);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldFindInventoryByProductAndWarehouse() {
        InventoryJpaEntity entity = mock(InventoryJpaEntity.class);
        Inventory inventory = Inventory.reconstitute(
                1L, 10L, 20L, 100,0L
        );

        when(jpaRepository.findByProductIdAndWarehouseId(10L, 20L))
                .thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(inventory);

        Optional<Inventory> result =
                adapter.findByProductIdAndWarehouseId(10L, 20L);

        assertThat(result).contains(inventory);
        verify(jpaRepository)
                .findByProductIdAndWarehouseId(10L, 20L);
    }

    @Test
    void shouldReturnEmptyWhenProductWarehouseInventoryDoesNotExist() {
        when(jpaRepository.findByProductIdAndWarehouseId(10L, 20L))
                .thenReturn(Optional.empty());

        Optional<Inventory> result =
                adapter.findByProductIdAndWarehouseId(10L, 20L);

        assertThat(result).isEmpty();
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldCheckWhetherInventoryExists() {
        when(jpaRepository.existsByProductIdAndWarehouseId(10L, 20L))
                .thenReturn(true);

        assertThat(adapter.existsByProductIdAndWarehouseId(10L, 20L))
                .isTrue();

        verify(jpaRepository)
                .existsByProductIdAndWarehouseId(10L, 20L);
    }

    @Test
    void shouldReturnFalseWhenInventoryDoesNotExist() {
        when(jpaRepository.existsByProductIdAndWarehouseId(10L, 20L))
                .thenReturn(false);

        assertThat(adapter.existsByProductIdAndWarehouseId(10L, 20L))
                .isFalse();
    }

    @Test
    void shouldReconstituteInventoryWithVersion() {
        Inventory inventory = Inventory.reconstitute(
                1L,
                10L,
                1L,
                100,
                5L
        );

        assertThat(inventory.getVersion()).isEqualTo(5L);
    }

    @Test
    void shouldRejectNegativeVersion() {
        assertThatThrownBy(() -> Inventory.reconstitute(
                1L,
                10L,
                1L,
                100,
                -1L
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Inventory version must not be null or negative");
    }

    @Test
    void shouldRejectNullVersion() {
        assertThatThrownBy(() -> Inventory.reconstitute(
                1L,
                10L,
                1L,
                100,
                null
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
