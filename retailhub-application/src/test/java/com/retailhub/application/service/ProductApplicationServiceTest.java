package com.retailhub.application.service;

import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.application.dto.request.product.CreateProductRequest;
import com.retailhub.application.dto.request.product.UpdateProductRequest;
import com.retailhub.application.dto.response.product.ProductResponse;
import com.retailhub.application.exception.DuplicateResourceException;
import com.retailhub.application.exception.ResourceNotFoundException;
import com.retailhub.application.mapper.ProductApplicationMapper;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Category;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductApplicationServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductApplicationMapper mapper;

    @InjectMocks
    private ProductApplicationService service;

    @Test
    void shouldCreateProductSuccessfully() {
        Category category = Category.reconstitute(
                1L,
                "Electronics",
                "Devices",
                true
        );

        Product savedProduct = new Product(
                category.getId(),
                "SKU-001",
                "Laptop",
                "Business laptop",
                Money.of(new BigDecimal("1500.00"), "USD"),
                10
        );

        ProductResponse expected = new ProductResponse(
                1L, 1L, "SKU-001", "Laptop", "Business laptop",
                new BigDecimal("1500.00"), "USD", 10, true
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.existsBySku("SKU-001"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        when(mapper.toResponse(savedProduct))
                .thenReturn(expected);

        ProductResponse result = service.create(
                new CreateProductRequest(
                        1L, "SKU-001", "Laptop", "Business laptop",
                        new BigDecimal("1500.00"), "USD", 10
                )
        );

        assertThat(result).isEqualTo(expected);

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldRejectDuplicateSku() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(new Category("Electronics", null)));

        when(productRepository.existsBySku("SKU-001"))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(
                new CreateProductRequest(
                        1L, "SKU-001", "Laptop", null,
                        new BigDecimal("1500.00"), "USD", 10
                )
        )).isInstanceOf(DuplicateResourceException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectProductWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(
                new CreateProductRequest(
                        1L, "SKU-001", "Laptop", null,
                        new BigDecimal("1500.00"), "USD", 10
                )
        )).isInstanceOf(ResourceNotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidPrice() {
        assertThatThrownBy(() -> service.create(
                new CreateProductRequest(
                        1L, "SKU-001", "Laptop", null,
                        BigDecimal.ZERO, "USD", 10
                )
        )).isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(categoryRepository, productRepository);
    }

    @Test
    void shouldGetProductById() {
        Product product = Product.reconstitute(
                1L, 1L, "SKU-001", "Laptop", null,
                Money.of(new BigDecimal("1500.00"), "USD"),
                10, true
        );

        ProductResponse expected = new ProductResponse(
                1L, 1L, "SKU-001", "Laptop", null,
                new BigDecimal("1500.00"), "USD", 10, true
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(mapper.toResponse(product))
                .thenReturn(expected);

        assertThat(service.getById(1L)).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenProductDoesNotExist() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldDeactivateProduct() {
        Product product = Product.reconstitute(
                1L, 1L, "SKU-001", "Laptop", null,
                Money.of(new BigDecimal("1500.00"), "USD"),
                10, true
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.deactivate(1L);

        assertThat(product.isActive()).isFalse();
        verify(productRepository).save(product);
    }

    @Test
    void shouldUpdateProductSuccessfully() {
        Product existing = Product.reconstitute(
                1L, 1L, "SKU-001", "Old Laptop", null,
                Money.of(new BigDecimal("1000.00"), "USD"),
                5, true
        );

        Product saved = Product.reconstitute(
                1L, 1L, "SKU-001", "New Laptop", "Updated",
                Money.of(new BigDecimal("1800.00"), "USD"),
                20, true
        );

        ProductResponse expected = new ProductResponse(
                1L, 1L, "SKU-001", "New Laptop", "Updated",
                new BigDecimal("1800.00"), "USD", 20, true
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(new Category("Electronics", null)));

        when(productRepository.save(any(Product.class)))
                .thenReturn(saved);

        when(mapper.toResponse(saved))
                .thenReturn(expected);

        ProductResponse result = service.update(
                1L,
                new UpdateProductRequest(
                        1L, "New Laptop", "Updated",
                        new BigDecimal("1800.00"), "USD", 20
                )
        );

        assertThat(result).isEqualTo(expected);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldSearchProductsSuccessfully() {
        // Arrange
        Product product = Product.reconstitute(
                1L,
                1L,
                "SKU-001",
                "Laptop",
                "Business laptop",
                Money.of(new BigDecimal("1500.00"), "USD"),
                10,
                true
        );

        ProductResponse expected = new ProductResponse(
                1L, 1L, "SKU-001", "Laptop", "Business laptop",
                new BigDecimal("1500.00"), "USD", 10, true
        );

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                PageRequest.defaultRequest(),
                1L,
                true,
                new BigDecimal("1000.00"),
                new BigDecimal("2000.00")
        );

        PageResult<Product> repositoryResult = new PageResult<>(
                List.of(product),
                0,
                10,
                1,
                1
        );

        when(productRepository.search(criteria))
                .thenReturn(repositoryResult);

        when(mapper.toResponse(product))
                .thenReturn(expected);

        // Act
        PageResult<ProductResponse> result = service.search(criteria);

        // Assert
        assertThat(result.content())
                .containsExactly(expected);

        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(1);

        verify(productRepository).search(criteria);
        verify(mapper).toResponse(product);
    }
}