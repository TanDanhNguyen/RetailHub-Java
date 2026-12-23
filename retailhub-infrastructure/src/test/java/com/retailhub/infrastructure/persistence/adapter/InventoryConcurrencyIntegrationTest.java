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
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
class InventoryConcurrencyIntegrationTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldRejectConcurrentUpdateWhenInventoryVersionIsStale() {

        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        // Arrange: Create test data
        Category category = categoryRepository.save(
                new Category(
                        "Concurrency Category" + testId,
                        "Category for inventory concurrency test"
                )
        );

        Product product = productRepository.save(
                new Product(
                        category.getId(),
                        "CONC-" + testId,
                        "Concurrency Product " + testId,
                        "Product for concurrency test",
                        Money.of(new BigDecimal("100.00"), "USD")
                )
        );

        Warehouse warehouse = warehouseRepository.save(
                new Warehouse(
                        "CONC-WH-" + testId,
                        "Concurrency Warehouse " + testId,
                        "Ho Chi Minh City"
                )
        );

        Inventory saved = inventoryRepository.save(
                new Inventory(product.getId(), warehouse.getId(), 100)
        );

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        // Both transactions read the same initial version.
        Inventory firstSnapshot = transactionTemplate.execute(status ->
                inventoryRepository.findById(saved.getId()).orElseThrow()
        );

        Inventory secondSnapshot = transactionTemplate.execute(status ->
                inventoryRepository.findById(saved.getId()).orElseThrow()
        );

        assertThat(firstSnapshot).isNotNull();
        assertThat(secondSnapshot).isNotNull();
        assertThat(firstSnapshot.getVersion())
                .isEqualTo(secondSnapshot.getVersion());

        // Transaction 1: Update and commit successfully.
        firstSnapshot.receive(50);

        transactionTemplate.executeWithoutResult(status ->
                inventoryRepository.save(firstSnapshot)
        );

        // Transaction 2: Update using the stale version.
        secondSnapshot.receive(30);

        assertThatThrownBy(() ->
                transactionTemplate.executeWithoutResult(status ->
                        inventoryRepository.save(secondSnapshot)
                )
        ).isInstanceOf(OptimisticLockingFailureException.class);

        // Assert: Transaction 1's update remains unchanged.
        Inventory finalInventory = inventoryRepository.findById(saved.getId())
                .orElseThrow();

        assertThat(finalInventory.getQuantity()).isEqualTo(150);
        assertThat(finalInventory.getVersion())
                .isGreaterThan(firstSnapshot.getVersion());
    }
}
