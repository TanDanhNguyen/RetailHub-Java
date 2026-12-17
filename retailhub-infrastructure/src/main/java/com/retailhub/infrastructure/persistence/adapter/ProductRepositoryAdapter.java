package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.application.port.output.repository.ProductRepository;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Product;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import com.retailhub.infrastructure.persistence.entity.ProductJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.ProductMapper;
import com.retailhub.infrastructure.persistence.repository.CategoryJpaRepository;
import com.retailhub.infrastructure.persistence.repository.ProductJpaRepository;
import com.retailhub.infrastructure.persistence.specification.ProductSpecification;
import com.retailhub.infrastructure.persistence.specification.SortFieldValidator;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Repository
public class ProductRepositoryAdapter implements ProductRepository {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "name",
            "sku",
            "price",
            "stockQuantity",
            "createdAt",
            "updatedAt"
    );

    private final ProductJpaRepository productJpaRepository;
    private final CategoryJpaRepository categoryJpaRepository;
    private final ProductMapper mapper;

    public ProductRepositoryAdapter(
            ProductJpaRepository productJpaRepository,
            CategoryJpaRepository categoryJpaRepository,
            ProductMapper mapper
    ) {
        this.productJpaRepository = productJpaRepository;
        this.categoryJpaRepository = categoryJpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Product save(Product product) {
        if (product == null) {
            throw new IllegalArgumentException(
                    "Product must not be null"
            );
        }

        CategoryJpaEntity category = categoryJpaRepository
                .findById(product.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Category not found: " + product.getCategoryId()
                ));

        ProductJpaEntity entity;

        if (product.isPersisted()) {
            entity = productJpaRepository.findById(product.getId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Product not found: " + product.getId()
                    ));

            mapper.updateJpaEntity(product, entity, category);
        } else {
            entity = mapper.toJpaEntity(product, category);
        }

        ProductJpaEntity savedEntity =
                productJpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productJpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findBySku(String sku) {
        return productJpaRepository.findBySku(sku)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Product> search(
            ProductSearchCriteria criteria
    ) {
        if (criteria == null) {
            throw new IllegalArgumentException(
                    "Search criteria must not be null"
            );
        }

        PageRequest request = criteria.pageRequest();

        Sort sort = SortFieldValidator.toSort(
                request,
                ALLOWED_SORT_FIELDS
        );

        Pageable pageable = org.springframework.data.domain.PageRequest.of(
                request.page(),
                request.size(),
                sort
        );

        Page<ProductJpaEntity> page = productJpaRepository.findAll(
                ProductSpecification.byCriteria(criteria),
                pageable
        );

        return new PageResult<>(
                page.getContent()
                        .stream()
                        .map(mapper::toDomain)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public boolean existsBySku(String sku) {
        return productJpaRepository.existsBySku(sku);
    }
}