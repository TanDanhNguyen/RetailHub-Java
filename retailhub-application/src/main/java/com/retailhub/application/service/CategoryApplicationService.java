package com.retailhub.application.service;

import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.application.dto.request.category.CreateCategoryRequest;
import com.retailhub.application.dto.request.category.UpdateCategoryRequest;
import com.retailhub.application.dto.response.category.CategoryResponse;
import com.retailhub.application.exception.DuplicateResourceException;
import com.retailhub.application.exception.ResourceNotFoundException;
import com.retailhub.application.mapper.CategoryApplicationMapper;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Category;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryApplicationService {

    private final CategoryRepository categoryRepository;
    private final CategoryApplicationMapper mapper;

    public CategoryApplicationService(
            CategoryRepository categoryRepository,
            CategoryApplicationMapper mapper
    ) {
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {
        validateRequest(request);

        String name = request.name().trim();

        if (categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException(
                    "Category name already exists: " + name
            );
        }

        Category category = new Category(name, request.description());

        return mapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, UpdateCategoryRequest request) {
        validateId(id);
        validateRequest(request);

        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found: " + id
                ));

        String newName = request.name().trim();

        if (!existing.getName().equalsIgnoreCase(newName)
                && categoryRepository.existsByName(newName)) {
            throw new DuplicateResourceException(
                    "Category name already exists: " + newName
            );
        }

        existing.updateDetails(newName, request.description());

        return mapper.toResponse(categoryRepository.save(existing));
    }

    public CategoryResponse getById(Long id) {
        validateId(id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found: " + id
                ));

        return mapper.toResponse(category);
    }

    public PageResult<CategoryResponse> search(
            CategorySearchCriteria criteria
    ) {
        PageResult<Category> result = categoryRepository.search(criteria);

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

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found: " + id
                ));

        if (category.isActive()) {
            category.deactivate();
            categoryRepository.save(category);
        }
    }

    private void validateRequest(CreateCategoryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        validateRequiredText(request.name());

        if (request.name().trim().length() > 100) {
            throw new IllegalArgumentException("Category name must not exceed 100 characters");
        }

        if (request.description() != null
                && request.description().length() > 500) {
            throw new IllegalArgumentException(
                    "Category description must not exceed 500 characters"
            );
        }
    }

    private void validateRequest(UpdateCategoryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        validateRequiredText(request.name());

        if (request.name().trim().length() > 100) {
            throw new IllegalArgumentException("Category name must not exceed 100 characters");
        }

        if (request.description() != null
                && request.description().length() > 500) {
            throw new IllegalArgumentException(
                    "Category description must not exceed 500 characters"
            );
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID must be greater than zero");
        }
    }

    private void validateRequiredText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Category name must not be blank");
        }
    }
}