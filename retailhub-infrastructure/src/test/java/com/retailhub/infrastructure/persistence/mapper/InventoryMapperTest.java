
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Inventory;
import com.retailhub.infrastructure.persistence.entity.InventoryJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InventoryMapperTest {

    private InventoryMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new InventoryMapper();
    }

    @Test
    void shouldMapJpaEntityToDomain() {
        InventoryJpaEntity entity = mock(InventoryJpaEntity.class);

        when(entity.getId()).thenReturn(1L);
        when(entity.getProductId()).thenReturn(10L);
        when(entity.getWarehouseId()).thenReturn(20L);
        when(entity.getQuantity()).thenReturn(100);

        Inventory result = mapper.toDomain(entity);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getProductId()).isEqualTo(10L);
        assertThat(result.getWarehouseId()).isEqualTo(20L);
        assertThat(result.getQuantity()).isEqualTo(100);
    }

    @Test
    void shouldReturnNullWhenJpaEntityIsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void shouldMapDomainToJpaEntity() {
        Inventory inventory = new Inventory(10L, 20L, 100);

        InventoryJpaEntity result = mapper.toJpaEntity(inventory);

        assertThat(result.getProductId()).isEqualTo(10L);
        assertThat(result.getWarehouseId()).isEqualTo(20L);
        assertThat(result.getQuantity()).isEqualTo(100);
        assertThat(result.getVersion()).isEqualTo(0L);
    }

    @Test
    void shouldReturnNullWhenDomainIsNull() {
        assertThat(mapper.toJpaEntity(null)).isNull();
    }

    @Test
    void shouldUpdateJpaEntityQuantity() {
        InventoryJpaEntity entity = new InventoryJpaEntity(
                10L,
                20L,
                50
        );

        Inventory inventory = new Inventory(10L, 20L, 150);

        mapper.updateJpaEntity(inventory, entity);

        assertThat(entity.getProductId()).isEqualTo(10L);
        assertThat(entity.getWarehouseId()).isEqualTo(20L);
        assertThat(entity.getQuantity()).isEqualTo(150);
    }

    @Test
    void shouldDoNothingWhenUpdatingWithNullArguments() {
        InventoryJpaEntity entity = new InventoryJpaEntity(
                10L,
                20L,
                50
        );

        mapper.updateJpaEntity(null, entity);

        assertThat(entity.getQuantity()).isEqualTo(50);

        mapper.updateJpaEntity(
                new Inventory(10L, 20L, 100),
                null
        );

        assertThat(entity.getQuantity()).isEqualTo(50);
    }
}
