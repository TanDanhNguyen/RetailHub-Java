package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.domain.entity.Warehouse;
import com.retailhub.infrastructure.persistence.entity.WarehouseJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.WarehouseMapper;
import com.retailhub.infrastructure.persistence.repository.WarehouseJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.jpa.JpaObjectRetrievalFailureException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseRepositoryAdapterTest {

    @Mock
    private WarehouseJpaRepository jpaRepository;

    @Mock
    private WarehouseMapper mapper;

    @InjectMocks
    private WarehouseRepositoryAdapter adapter;

    private Warehouse warehouse;

    @BeforeEach
    void setUp() {
        warehouse = new Warehouse(
                "MAIN",
                "Main Warehouse",
                "Ho Chi Minh City"
        );
    }

    @Test
    void shouldSaveNewWarehouse() {
        WarehouseJpaEntity entity = mock(WarehouseJpaEntity.class);
        Warehouse savedWarehouse = Warehouse.reconstitute(
                1L,
                "MAIN",
                "Main Warehouse",
                "Ho Chi Minh City",
                true
        );

        when(mapper.toJpaEntity(warehouse)).thenReturn(entity);
        when(jpaRepository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(savedWarehouse);

        Warehouse result = adapter.save(warehouse);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCode()).isEqualTo("MAIN");

        verify(mapper).toJpaEntity(warehouse);
        verify(jpaRepository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void shouldFindWarehouseById() {
        WarehouseJpaEntity entity = mock(WarehouseJpaEntity.class);

        when(jpaRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(warehouse);

        Optional<Warehouse> result = adapter.findById(1L);

        assertThat(result).contains(warehouse);
        verify(jpaRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenWarehouseIdDoesNotExist() {
        when(jpaRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Warehouse> result = adapter.findById(999L);

        assertThat(result).isEmpty();
        verify(jpaRepository).findById(999L);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldFindWarehouseByCode() {
        WarehouseJpaEntity entity = mock(WarehouseJpaEntity.class);

        when(jpaRepository.findByCode("MAIN")).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(warehouse);

        Optional<Warehouse> result = adapter.findByCode("MAIN");

        assertThat(result).contains(warehouse);
        verify(jpaRepository).findByCode("MAIN");
    }

    @Test
    void shouldReturnEmptyWhenWarehouseCodeDoesNotExist() {
        when(jpaRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());

        Optional<Warehouse> result = adapter.findByCode("UNKNOWN");

        assertThat(result).isEmpty();
        verify(jpaRepository).findByCode("UNKNOWN");
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldCheckWhetherWarehouseCodeExists() {
        when(jpaRepository.existsByCode("MAIN")).thenReturn(true);

        boolean result = adapter.existsByCode("MAIN");

        assertThat(result).isTrue();
        verify(jpaRepository).existsByCode("MAIN");
    }

    @Test
    void shouldReturnFalseWhenWarehouseCodeDoesNotExist() {
        when(jpaRepository.existsByCode("UNKNOWN")).thenReturn(false);

        boolean result = adapter.existsByCode("UNKNOWN");

        assertThat(result).isFalse();
        verify(jpaRepository).existsByCode("UNKNOWN");
    }
}