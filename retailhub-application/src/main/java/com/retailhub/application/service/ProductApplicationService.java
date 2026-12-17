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
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductApplicationService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductApplicationMapper mapper;

    public ProductApplicationService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductApplicationMapper mapper
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        validateCreateRequest(request);

        if (!categoryRepository.findById(request.categoryId()).isPresent()) {
            throw new ResourceNotFoundException(
                    "Category not found: " + request.categoryId()
            );
        }

        if (productRepository.existsBySku(request.sku().trim())) {
            throw new DuplicateResourceException(
                    "Product SKU already exists: " + request.sku()
            );
        }

        Money price = Money.of(request.price(), request.currencyCode());

        Product product = new Product(
                request.categoryId(),
                request.sku().trim(),
                request.name().trim(),
                request.description(),
                price,
                request.stockQuantity()
        );

        return mapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request) {
        validateId(id);
        validateUpdateRequest(request);

        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found: " + id
                ));

        if (!categoryRepository.findById(request.categoryId()).isPresent()) {
            throw new ResourceNotFoundException(
                    "Category not found: " + request.categoryId()
            );
        }

        Product updated = Product.reconstitute(
                existing.getId(),
                request.categoryId(),
                existing.getSku(),
                request.name().trim(),
                request.description(),
                Money.of(request.price(), request.currencyCode()),
                request.stockQuantity(),
                existing.isActive()
        );

        return mapper.toResponse(productRepository.save(updated));
    }

    public ProductResponse getById(Long id) {
        validateId(id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found: " + id
                ));

        return mapper.toResponse(product);
    }

    public ProductResponse getBySku(String sku) {
        validateRequiredText(sku, "SKU");

        Product product = productRepository.findBySku(sku.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with SKU: " + sku
                ));

        return mapper.toResponse(product);
    }

    public PageResult<ProductResponse> search(
            ProductSearchCriteria criteria
    ) {
        PageResult<Product> result = productRepository.search(criteria);

        return new PageResult<>(
                result.content()
                        .stream()
                        .map(mapper::toResponse)
                        .toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        );
    }

    @Transactional
    public void deactivate(Long id) {
        validateId(id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found: " + id
                ));

        if (product.isActive()) {
            product.deactivate();
            productRepository.save(product);
        }
    }

    private void validateCreateRequest(CreateProductRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        validateId(request.categoryId());
        validateRequiredText(request.sku(), "SKU");
        validateRequiredText(request.name(), "Product name");

        if (request.sku().trim().length() > 50) {
            throw new IllegalArgumentException("SKU must not exceed 50 characters");
        }

        if (request.name().trim().length() > 200) {
            throw new IllegalArgumentException("Product name must not exceed 200 characters");
        }

        if (request.price() == null || request.price().signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        validateRequiredText(request.currencyCode(), "Currency code");

        if (request.currencyCode().trim().length() != 3) {
            throw new IllegalArgumentException("Currency code must contain 3 characters");
        }

        if (request.stockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity must not be negative");
        }
    }

    private void validateUpdateRequest(UpdateProductRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        validateId(request.categoryId());
        validateRequiredText(request.name(), "Product name");

        if (request.name().trim().length() > 200) {
            throw new IllegalArgumentException("Product name must not exceed 200 characters");
        }

        if (request.price() == null || request.price().signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        validateRequiredText(request.currencyCode(), "Currency code");

        if (request.currencyCode().trim().length() != 3) {
            throw new IllegalArgumentException("Currency code must contain 3 characters");
        }

        if (request.stockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity must not be negative");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID must be greater than zero");
        }
    }

    private void validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}