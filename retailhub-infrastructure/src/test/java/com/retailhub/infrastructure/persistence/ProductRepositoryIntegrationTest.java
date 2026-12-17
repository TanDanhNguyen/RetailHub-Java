
package com.retailhub.infrastructure.persistence;

import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.SortDirection;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import org.junit.jupiter.api.BeforeEach;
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
class ProductRepositoryIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category category;

    @BeforeEach
    void setUp() {
        category = categoryRepository.save(
                new Category(
                        "Product Integration Category",
                        "Category for product integration tests"
                )
        );
    }

    @Test
    void shouldSaveAndFindProduct() {
        // Arrange
        Product product = new Product(
                category.getId(),
                "INT-SKU-001",
                "Integration Laptop",
                "Laptop created by integration test",
                Money.of(new BigDecimal("1500.00"), "USD"),
                20
        );

        // Act
        Product savedProduct = productRepository.save(product);

        // Assert
        assertThat(savedProduct.getId()).isNotNull();
        assertThat(savedProduct.getCategoryId())
                .isEqualTo(category.getId());
        assertThat(savedProduct.getSku())
                .isEqualTo("INT-SKU-001");
        assertThat(savedProduct.getName())
                .isEqualTo("Integration Laptop");
        assertThat(savedProduct.getPrice().amount())
                .isEqualByComparingTo("1500.00");
        assertThat(savedProduct.getStockQuantity()).isEqualTo(20);

        Product foundProduct = productRepository
                .findById(savedProduct.getId())
                .orElseThrow();

        assertThat(foundProduct.getSku())
                .isEqualTo("INT-SKU-001");
        assertThat(foundProduct.getCategoryId())
                .isEqualTo(category.getId());
    }

    @Test
    void shouldFindProductBySku() {
        // Arrange
        Product product = new Product(
                category.getId(),
                "INT-SKU-002",
                "Integration Monitor",
                "Monitor",
                Money.of(new BigDecimal("300.00"), "USD"),
                15
        );

        productRepository.save(product);

        // Act
        var result = productRepository.findBySku("INT-SKU-002");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getName())
                .isEqualTo("Integration Monitor");
    }

    @Test
    void shouldUpdateExistingProduct() {
        // Arrange
        Product product = new Product(
                category.getId(),
                "INT-SKU-003",
                "Old Laptop",
                "Old description",
                Money.of(new BigDecimal("1000.00"), "USD"),
                10
        );

        Product savedProduct = productRepository.save(product);

        Product updatedProduct = Product.reconstitute(
                savedProduct.getId(),
                category.getId(),
                "INT-SKU-003",
                "Updated Laptop",
                "Updated description",
                Money.of(new BigDecimal("1800.00"), "USD"),
                25,
                true
        );

        // Act
        Product result = productRepository.save(updatedProduct);

        // Assert
        assertThat(result.getId()).isEqualTo(savedProduct.getId());
        assertThat(result.getName()).isEqualTo("Updated Laptop");
        assertThat(result.getDescription())
                .isEqualTo("Updated description");
        assertThat(result.getPrice().amount())
                .isEqualByComparingTo("1800.00");
        assertThat(result.getStockQuantity()).isEqualTo(25);
    }

    @Test
    void shouldFindAllActiveProducts() {
        // Arrange
        Product product = new Product(
                category.getId(),
                "INT-SKU-004",
                "Active Product",
                null,
                Money.of(new BigDecimal("500.00"), "USD"),
                5
        );

        productRepository.save(product);

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                PageRequest.defaultRequest(),
                null,   // categoryId
                true,   // active
                null,   // minPrice
                null    // maxPrice
        );

        // Act
        var result = productRepository.search(criteria);

        // Assert
        assertThat(result.content())
                .isNotEmpty()
                .allMatch(Product::isActive);
    }

    @Test
    void shouldCheckWhetherSkuExists() {
        // Arrange
        Product product = new Product(
                category.getId(),
                "INT-SKU-005",
                "Existing Product",
                null,
                Money.of(new BigDecimal("200.00"), "USD"),
                5
        );

        productRepository.save(product);

        // Act
        boolean exists = productRepository.existsBySku("INT-SKU-005");

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void shouldFindAllProducts() {
        // Arrange
        productRepository.save(new Product(
                category.getId(),
                "INT-SKU-006",
                "Product A",
                null,
                Money.of(new BigDecimal("100.00"), "USD"),
                10
        ));

        productRepository.save(new Product(
                category.getId(),
                "INT-SKU-007",
                "Product B",
                null,
                Money.of(new BigDecimal("200.00"), "USD"),
                20
        ));

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                PageRequest.defaultRequest(),
                null,
                null,
                null,
                null
        );

        // Act
        var result = productRepository.search(criteria);

        // Assert
        assertThat(result.content()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(result.totalElements()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void shouldFindProductsByCategoryId() {
        // Arrange
        productRepository.save(new Product(
                category.getId(),
                "INT-SKU-008",
                "Category Product",
                null,
                Money.of(new BigDecimal("300.00"), "USD"),
                10
        ));

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                PageRequest.defaultRequest(),
                category.getId(),
                null,
                null,
                null
        );

        // Act
        var result = productRepository.search(criteria);

        // Assert
        assertThat(result.content())
                .isNotEmpty()
                .allMatch(product ->
                        product.getCategoryId().equals(category.getId())
                );
    }

    @Test
    void shouldFindProductsByPriceRange() {
        // Arrange
        productRepository.save(new Product(
                category.getId(),
                "INT-SKU-009",
                "Budget Product",
                null,
                Money.of(new BigDecimal("100.00"), "USD"),
                10
        ));

        productRepository.save(new Product(
                category.getId(),
                "INT-SKU-010",
                "Premium Product",
                null,
                Money.of(new BigDecimal("500.00"), "USD"),
                10
        ));

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                PageRequest.defaultRequest(),
                null,
                null,
                new BigDecimal("200.00"),
                new BigDecimal("600.00")
        );

        // Act
        var result = productRepository.search(criteria);

        // Assert
        assertThat(result.content())
                .isNotEmpty()
                .allMatch(product ->
                        product.getPrice().amount()
                                .compareTo(new BigDecimal("200.00")) >= 0
                                && product.getPrice().amount()
                                .compareTo(new BigDecimal("600.00")) <= 0
                );
    }

    @Test
    void shouldReturnProductsWithPagination() {
        // Arrange
        for (int i = 11; i <= 15; i++) {
            productRepository.save(new Product(
                    category.getId(),
                    "INT-SKU-" + i,
                    "Pagination Product " + i,
                    null,
                    Money.of(new BigDecimal("100.00"), "USD"),
                    10
            ));
        }

        PageRequest pageRequest = new PageRequest(
                0,
                2,
                "name",
                SortDirection.ASC
        );

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                pageRequest,
                category.getId(),
                null,
                null,
                null
        );

        // Act
        var result = productRepository.search(criteria);

        // Assert
        assertThat(result.content()).hasSize(2);
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isGreaterThanOrEqualTo(5);
        assertThat(result.totalPages()).isGreaterThanOrEqualTo(3);
    }
}
