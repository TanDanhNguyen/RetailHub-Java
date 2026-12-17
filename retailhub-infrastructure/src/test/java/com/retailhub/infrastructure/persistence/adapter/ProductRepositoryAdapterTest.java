
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import com.retailhub.infrastructure.persistence.entity.ProductJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.ProductMapper;
import com.retailhub.infrastructure.persistence.repository.CategoryJpaRepository;
import com.retailhub.infrastructure.persistence.repository.ProductJpaRepository;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryAdapterTest {

    @Mock
    private ProductJpaRepository productJpaRepository;

    @Mock
    private CategoryJpaRepository categoryJpaRepository;

    @Mock
    private ProductMapper mapper;

    @InjectMocks
    private ProductRepositoryAdapter adapter;

    private CategoryJpaEntity categoryEntity;
    private Product product;
    private ProductJpaEntity productEntity;

    @BeforeEach
    void setUp() {
        categoryEntity = new CategoryJpaEntity(
                "Computers",
                "Computer products",
                true
        );

        product = new Product(
                1L,
                "SKU-001",
                "Laptop",
                "Gaming laptop",
                Money.of(new BigDecimal("1500.00"), "USD"),
                10
        );

        productEntity = new ProductJpaEntity(
                categoryEntity,
                "SKU-001",
                "Laptop",
                "Gaming laptop",
                new BigDecimal("1500.00"),
                "USD",
                10,
                true
        );
    }

    @Test
    void shouldSaveNewProduct() {
        when(categoryJpaRepository.findById(1L))
                .thenReturn(Optional.of(categoryEntity));

        when(mapper.toJpaEntity(product, categoryEntity))
                .thenReturn(productEntity);

        when(productJpaRepository.save(productEntity))
                .thenReturn(productEntity);

        when(mapper.toDomain(productEntity))
                .thenReturn(product);

        Product result = adapter.save(product);

        assertThat(result).isSameAs(product);

        verify(categoryJpaRepository).findById(1L);
        verify(mapper).toJpaEntity(product, categoryEntity);
        verify(productJpaRepository).save(productEntity);
        verify(mapper).toDomain(productEntity);

        verify(productJpaRepository, never()).findById(any());
    }

    @Test
    void shouldUpdateExistingProduct() {
        Product existingProduct = Product.reconstitute(
                10L,
                1L,
                "SKU-001",
                "Laptop",
                "Updated description",
                Money.of(new BigDecimal("1800.00"), "USD"),
                15,
                true
        );

        when(categoryJpaRepository.findById(1L))
                .thenReturn(Optional.of(categoryEntity));

        when(productJpaRepository.findById(10L))
                .thenReturn(Optional.of(productEntity));

        when(productJpaRepository.save(productEntity))
                .thenReturn(productEntity);

        when(mapper.toDomain(productEntity))
                .thenReturn(existingProduct);

        Product result = adapter.save(existingProduct);

        assertThat(result).isSameAs(existingProduct);

        verify(categoryJpaRepository).findById(1L);
        verify(productJpaRepository).findById(10L);
        verify(mapper).updateJpaEntity(
                existingProduct,
                productEntity,
                categoryEntity
        );
        verify(productJpaRepository).save(productEntity);
    }

    @Test
    void shouldThrowWhenCategoryDoesNotExist() {
        when(categoryJpaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.save(product))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Category not found: 1");

        verify(productJpaRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUpdatingNonExistingProduct() {
        Product existingProduct = Product.reconstitute(
                99L,
                1L,
                "SKU-001",
                "Laptop",
                "Gaming laptop",
                Money.of(new BigDecimal("1500.00"), "USD"),
                10,
                true
        );

        when(categoryJpaRepository.findById(1L))
                .thenReturn(Optional.of(categoryEntity));

        when(productJpaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.save(existingProduct))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Product not found: 99");

        verify(productJpaRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullProduct() {
        assertThatThrownBy(() -> adapter.save(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product must not be null");

        verifyNoInteractions(
                productJpaRepository,
                categoryJpaRepository,
                mapper
        );
    }

    @Test
    void shouldFindProductById() {
        when(productJpaRepository.findById(1L))
                .thenReturn(Optional.of(productEntity));

        when(mapper.toDomain(productEntity))
                .thenReturn(product);

        Optional<Product> result = adapter.findById(1L);

        assertThat(result).contains(product);
    }

    @Test
    void shouldReturnEmptyWhenProductDoesNotExist() {
        when(productJpaRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Product> result = adapter.findById(99L);

        assertThat(result).isEmpty();

        verifyNoInteractions(mapper);
    }

    @Test
    void shouldFindProductBySku() {
        when(productJpaRepository.findBySku("SKU-001"))
                .thenReturn(Optional.of(productEntity));

        when(mapper.toDomain(productEntity))
                .thenReturn(product);

        Optional<Product> result = adapter.findBySku("SKU-001");

        assertThat(result).contains(product);
    }

    @Test
    void shouldCheckWhetherSkuExists() {
        when(productJpaRepository.existsBySku("SKU-001"))
                .thenReturn(true);

        boolean result = adapter.existsBySku("SKU-001");

        assertThat(result).isTrue();

        verify(productJpaRepository).existsBySku("SKU-001");
    }


    @Test
    void shouldReturnEmptyWhenSkuDoesNotExist() {
        when(productJpaRepository.findBySku("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<Product> result = adapter.findBySku("UNKNOWN");

        assertThat(result).isEmpty();

        verifyNoInteractions(mapper);
    }

    @Test
    void shouldReturnFalseWhenSkuDoesNotExist() {
        when(productJpaRepository.existsBySku("UNKNOWN"))
                .thenReturn(false);

        boolean result = adapter.existsBySku("UNKNOWN");

        assertThat(result).isFalse();

        verify(productJpaRepository).existsBySku("UNKNOWN");
    }

    @Test
    void shouldReturnPagedProducts() {
        // Arrange
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                new com.retailhub.common.pagination.PageRequest(
                        0, 10, "name",
                        com.retailhub.common.pagination.SortDirection.ASC
                ),
                null,
                true,
                null,
                null
        );

        ProductJpaEntity entity = mock(ProductJpaEntity.class);
        Product product = mock(Product.class);

        Page<ProductJpaEntity> jpaPage = new PageImpl<>(
                List.of(entity),
                org.springframework.data.domain.PageRequest.of(0, 10),
                1
        );

        when(productJpaRepository.findAll(
                ArgumentMatchers.<Specification<ProductJpaEntity>>any(),
                any(Pageable.class)
        )).thenReturn(jpaPage);

        when(mapper.toDomain(entity)).thenReturn(product);

        // Act
        PageResult<Product> result = adapter.search(criteria);

        // Assert
        assertEquals(1, result.content().size());
        assertEquals(0, result.page());
        assertEquals(10, result.size());
        assertEquals(1, result.totalElements());
        assertEquals(1, result.totalPages());

        verify(productJpaRepository).findAll(
                ArgumentMatchers.<Specification<ProductJpaEntity>>any(),
                any(Pageable.class)
        );

        verify(mapper).toDomain(entity);
    }
}
