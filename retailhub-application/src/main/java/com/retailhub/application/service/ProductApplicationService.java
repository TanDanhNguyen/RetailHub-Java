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

        if (categoryRepository.findById(request.categoryId()).isEmpty()) {
            throw new ResourceNotFoundException(
                    "Category not found: " + request.categoryId()
            );
        }

        String sku = request.sku().trim();

        if (productRepository.existsBySku(sku)) {
            throw new DuplicateResourceException(
                    "Product SKU already exists: " + sku
            );
        }

        Product product = new Product(
                request.categoryId(),
                sku,
                request.name().trim(),
                request.description(),
                Money.of(request.price(), request.currencyCode())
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

        if (categoryRepository.findById(request.categoryId()).isEmpty()) {
            throw new ResourceNotFoundException(
                    "Category not found: " + request.categoryId()
            );
        }

        existing.changeCategory(request.categoryId());
        existing.updateDetails(
                request.name(),
                request.description()
        );
        existing.changePrice(
                Money.of(request.price(), request.currencyCode())
        );

        return mapper.toResponse(productRepository.save(existing));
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
            throw new IllegalArgumentException(
                    "Request must not be null"
            );
        }

        validateId(request.categoryId());
        validateRequiredText(request.sku(), "SKU");
        validateRequiredText(request.name(), "Product name");

        if (request.sku().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "SKU must not exceed 50 characters"
            );
        }

        validateNameLength(request.name());
        validatePrice(request.price());
        validateCurrencyCode(request.currencyCode());
    }

    private void validateUpdateRequest(UpdateProductRequest request) {
        if (request == null) {
            throw new IllegalArgumentException(
                    "Request must not be null"
            );
        }

        validateId(request.categoryId());
        validateNameLength(request.name());
        validatePrice(request.price());
        validateCurrencyCode(request.currencyCode());
    }

    private void validateNameLength(String name) {
        validateRequiredText(name, "Product name");

        if (name.trim().length() > 200) {
            throw new IllegalArgumentException(
                    "Product name must not exceed 200 characters"
            );
        }
    }

    private void validatePrice(java.math.BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Price must be greater than zero"
            );
        }
    }

    private void validateCurrencyCode(String currencyCode) {
        validateRequiredText(currencyCode, "Currency code");

        if (currencyCode.trim().length() != 3) {
            throw new IllegalArgumentException(
                    "Currency code must contain 3 characters"
            );
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be greater than zero"
            );
        }
    }

    private void validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank"
            );
        }
    }
}