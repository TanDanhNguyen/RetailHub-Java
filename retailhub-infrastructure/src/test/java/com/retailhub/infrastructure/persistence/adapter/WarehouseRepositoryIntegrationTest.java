
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.domain.entity.Warehouse;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
@Transactional
class WarehouseRepositoryIntegrationTest {

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Test
    void shouldSaveAndFindWarehouse() {
        Warehouse warehouse = new Warehouse(
                "WH-TEST-001",
                "Integration Test Warehouse",
                "Ho Chi Minh City"
        );

        Warehouse saved = warehouseRepository.save(warehouse);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCode()).isEqualTo("WH-TEST-001");
        assertThat(saved.getName()).isEqualTo("Integration Test Warehouse");
        assertThat(saved.getAddress()).isEqualTo("Ho Chi Minh City");
        assertThat(saved.isActive()).isTrue();

        Warehouse found = warehouseRepository.findById(saved.getId())
                .orElseThrow();

        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getCode()).isEqualTo("WH-TEST-001");
        assertThat(found.getName()).isEqualTo("Integration Test Warehouse");
    }

    @Test
    void shouldFindWarehouseByCode() {
        Warehouse saved = warehouseRepository.save(
                new Warehouse(
                        "WH-TEST-002",
                        "Warehouse By Code",
                        "Ha Noi"
                )
        );

        var result = warehouseRepository.findByCode("WH-TEST-002");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
        assertThat(result.get().getCode()).isEqualTo("WH-TEST-002");
    }

    @Test
    void shouldReturnEmptyWhenWarehouseDoesNotExist() {
        var result = warehouseRepository.findByCode("WH-NOT-EXIST");

        assertThat(result).isEmpty();
    }

    @Test
    void shouldCheckWhetherWarehouseCodeExists() {
        warehouseRepository.save(
                new Warehouse(
                        "WH-TEST-003",
                        "Warehouse Exists",
                        null
                )
        );

        assertThat(warehouseRepository.existsByCode("WH-TEST-003"))
                .isTrue();

        assertThat(warehouseRepository.existsByCode("WH-NOT-EXIST"))
                .isFalse();
    }

    @Test
    void shouldUpdateWarehouseDetails() {
        Warehouse saved = warehouseRepository.save(
                new Warehouse(
                        "WH-TEST-004",
                        "Old Warehouse Name",
                        "Old Address"
                )
        );

        saved.updateDetails(
                "Updated Warehouse Name",
                "Updated Address"
        );

        Warehouse updated = warehouseRepository.save(saved);

        assertThat(updated.getId()).isEqualTo(saved.getId());
        assertThat(updated.getCode()).isEqualTo("WH-TEST-004");
        assertThat(updated.getName()).isEqualTo("Updated Warehouse Name");
        assertThat(updated.getAddress()).isEqualTo("Updated Address");
    }

    @Test
    void shouldDeactivateWarehouse() {
        Warehouse saved = warehouseRepository.save(
                new Warehouse(
                        "WH-TEST-005",
                        "Warehouse To Deactivate",
                        null
                )
        );

        saved.deactivate();

        Warehouse updated = warehouseRepository.save(saved);

        assertThat(updated.isActive()).isFalse();
    }
}
