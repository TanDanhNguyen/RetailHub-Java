package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.dto.inventory.ReceiveStockCommand;
import com.retailhub.application.service.inventory.StockMovementService;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import com.retailhub.infrastructure.persistence.entity.InventoryJpaEntity;
import com.retailhub.infrastructure.persistence.entity.StockMovementJpaEntity;
import com.retailhub.infrastructure.persistence.repository.InventoryJpaRepository;
import com.retailhub.infrastructure.persistence.repository.StockMovementJpaRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
@Import(StockMovementService.class)
class StockMovementAuditIntegrationTest {

    @Autowired
    private StockMovementService stockMovementService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private InventoryJpaRepository inventoryJpaRepository;

    @Autowired
    private StockMovementJpaRepository stockMovementJpaRepository;

    @Test
    void shouldPopulateAuditFieldsWhenReceivingStock() {
        // Arrange
        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        String auditor = "audit-test-user";

        Category category = categoryRepository.save(
                new Category(
                        "Audit Category " + testId,
                        "Category for audit integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "AUDIT-" + testId,
                        "Audit Product " + testId,
                        "Product for audit integration test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "AUDIT-WH-" + testId,
                        "Audit Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        auditor,
                        "N/A",
                        List.of()
                )
        );

        try {
            // Act
            stockMovementService.receive(
                    new ReceiveStockCommand(
                            product.getId(),
                            warehouse.getId(),
                            50,
                            "Audit integration test"
                    )
            );
        } finally {
            SecurityContextHolder.clearContext();
        }

        // Assert: Inventory audit fields
        InventoryJpaEntity inventory = inventoryJpaRepository
                .findByProductIdAndWarehouseId(
                        product.getId(),
                        warehouse.getId()
                )
                .orElseThrow();

        assertThat(inventory.getQuantity()).isEqualTo(50);

        assertThat(inventory.getCreatedAt()).isNotNull();
        assertThat(inventory.getUpdatedAt()).isNotNull();

        assertThat(inventory.getCreatedBy()).isEqualTo(auditor);
        assertThat(inventory.getUpdatedBy()).isEqualTo(auditor);

        // Assert: Stock movement audit fields
        StockMovementJpaEntity movement = stockMovementJpaRepository
                .findAllByProductIdOrderByOccurredAtDesc(product.getId())
                .stream()
                .findFirst()
                .orElseThrow();

        assertThat(movement.getCreatedAt()).isNotNull();
        assertThat(movement.getUpdatedAt()).isNotNull();

        assertThat(movement.getCreatedBy()).isEqualTo(auditor);
        assertThat(movement.getUpdatedBy()).isEqualTo(auditor);
    }
}
