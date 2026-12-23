package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.dto.inventory.ReceiveStockCommand;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.StockMovementRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.application.service.inventory.StockMovementService;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.InfrastructureTestApplication;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
@Import(StockMovementService.class)
class StockMovementServiceIntegrationTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private StockMovementService stockMovementService;

    @MockitoBean
    private StockMovementRepository stockMovementRepository;

    @Test
    void shouldRollbackInventoryWhenStockMovementSaveFails() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        // Arrange
        Category category = categoryRepository.save(
                new Category(
                        "Rollback Test Category" + suffix,
                        "Category for rollback integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "ROLLBACK-TEST-" + suffix,
                        "Rollback Test Product" + suffix,
                        "Product for rollback integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "ROLLBACK-WH-"+ suffix,
                        "Rollback Test Warehouse" + suffix,
                        "Ho Chi Minh City"
                )
        );

        Inventory inventory = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 100)
        );

        doThrow(new RuntimeException("Simulated stock movement failure"))
                .when(stockMovementRepository)
                .save(any());

        // Act & Assert
        assertThatThrownBy(() ->
                stockMovementService.receive(
                        new ReceiveStockCommand(
                                product.getId(),
                                warehouse.getId(),
                                50,
                                "Rollback integration test"
                        )
                )
        ).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Simulated stock movement failure");

        // Verify database state after service transaction rollback
        Inventory actual = inventoryRepository.findById(inventory.getId())
                .orElseThrow();

        assertThat(actual.getQuantity()).isEqualTo(100);
    }
}