package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.InventoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.application.port.output.repository.WarehouseRepository;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Inventory;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.entity.Warehouse;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
@Transactional
class InventoryRepositoryIntegrationTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldSaveAndFindInventory() {
        // Arrange: Create Category first
        Category category = categoryRepository.save(
                new Category(
                        "Inventory Test Category",
                        "Category for inventory integration test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "INV-TEST-001",
                        "Inventory Test Product",
                        "Integration test product",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "INV-WH-001",
                        "Inventory Test Warehouse",
                        "Ho Chi Minh City"
                )
        );

        // Act
        Inventory saved = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 100)
        );

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getProductId()).isEqualTo(product.getId());
        assertThat(saved.getWarehouseId()).isEqualTo(warehouse.getId());
        assertThat(saved.getQuantity()).isEqualTo(100);

        Inventory found = inventoryRepository.findById(saved.getId())
                .orElseThrow();

        assertThat(found.getQuantity()).isEqualTo(100);
        assertThat(found.getProductId()).isEqualTo(product.getId());
        assertThat(found.getWarehouseId()).isEqualTo(warehouse.getId());
    }

    @Test
    void shouldFindInventoryByProductAndWarehouse() {
        Product product = createProduct("INV-TEST-002");
        Warehouse warehouse = createWarehouse("INV-WH-002");

        inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 50)
        );

        var result = inventoryRepository.findByProductIdAndWarehouseId(
                product.getId(),
                warehouse.getId()
        );

        assertThat(result).isPresent();
        assertThat(result.get().getQuantity()).isEqualTo(50);
    }

    @Test
    void shouldUpdateInventoryQuantity() {
        Product product = createProduct("INV-TEST-003");
        Warehouse warehouse = createWarehouse("INV-WH-003");

        Inventory saved = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 50)
        );

        saved.receive(30);

        Inventory updated = inventoryRepository.save(saved);

        assertThat(updated.getId()).isEqualTo(saved.getId());
        assertThat(updated.getQuantity()).isEqualTo(80);
    }

    @Test
    void shouldCheckWhetherInventoryExists() {
        Product product = createProduct("INV-TEST-004");
        Warehouse warehouse = createWarehouse("INV-WH-004");

        inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 25)
        );

        assertThat(inventoryRepository.existsByProductIdAndWarehouseId(
                product.getId(),
                warehouse.getId()
        )).isTrue();
    }

    private Product createProduct(String sku) {
        Category category = categoryRepository.save(
                new Category(
                        "Category " + sku,
                        "Integration test category"
                )
        );

        return productRepository.save(
                new Product(
                        category.getId(),
                        sku,
                        "Test Product " + sku,
                        null,
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );
    }

    private Warehouse createWarehouse(String code) {
        return warehouseRepository.save(
                new Warehouse(code, "Test Warehouse " + code, null)
        );
    }
}
