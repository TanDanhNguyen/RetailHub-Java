package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Warehouse;
import com.retailhub.infrastructure.persistence.entity.WarehouseJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WarehouseMapperTest {

    private WarehouseMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new WarehouseMapper();
    }

    @Test
    void shouldMapJpaEntityToDomain() {
        WarehouseJpaEntity entity = mock(WarehouseJpaEntity.class);

        when(entity.getId()).thenReturn(1L);
        when(entity.getCode()).thenReturn("MAIN");
        when(entity.getName()).thenReturn("Main Warehouse");
        when(entity.getAddress()).thenReturn("Ho Chi Minh City");
        when(entity.isActive()).thenReturn(true);

        Warehouse result = mapper.toDomain(entity);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCode()).isEqualTo("MAIN");
        assertThat(result.getName()).isEqualTo("Main Warehouse");
        assertThat(result.getAddress()).isEqualTo("Ho Chi Minh City");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void shouldMapDomainToJpaEntity() {
        Warehouse warehouse = new Warehouse(
                "MAIN",
                "Main Warehouse",
                "Ho Chi Minh City"
        );

        WarehouseJpaEntity result = mapper.toJpaEntity(warehouse);

        assertThat(result.getCode()).isEqualTo("MAIN");
        assertThat(result.getName()).isEqualTo("Main Warehouse");
        assertThat(result.getAddress()).isEqualTo("Ho Chi Minh City");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void shouldUpdateJpaEntityFromDomain() {
        WarehouseJpaEntity entity = new WarehouseJpaEntity(
                "MAIN",
                "Old Warehouse Name",
                "Old Address",
                true
        );

        Warehouse warehouse = new Warehouse(
                "MAIN",
                "Updated Warehouse Name",
                "Updated Address"
        );

        mapper.updateJpaEntity(warehouse, entity);

        assertThat(entity.getCode()).isEqualTo("MAIN");
        assertThat(entity.getName()).isEqualTo("Updated Warehouse Name");
        assertThat(entity.getAddress()).isEqualTo("Updated Address");
        assertThat(entity.isActive()).isTrue();
    }
}