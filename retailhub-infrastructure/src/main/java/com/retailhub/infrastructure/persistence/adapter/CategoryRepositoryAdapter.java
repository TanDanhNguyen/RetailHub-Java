package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Category;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.CategoryMapper;
import com.retailhub.infrastructure.persistence.repository.CategoryJpaRepository;
import com.retailhub.infrastructure.persistence.specification.CategorySpecification;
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
public class CategoryRepositoryAdapter implements CategoryRepository {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "name",
            "createdAt",
            "updatedAt"
    );

    private final CategoryJpaRepository jpaRepository;
    private final CategoryMapper mapper;

    public CategoryRepositoryAdapter(
            CategoryJpaRepository jpaRepository,
            CategoryMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Category save(Category category) {
        if (category == null) {
            throw new IllegalArgumentException(
                    "Category must not be null"
            );
        }

        CategoryJpaEntity entity;

        if (category.isPersisted()) {
            entity = jpaRepository.findById(category.getId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Category not found: " + category.getId()
                    ));

            mapper.updateJpaEntity(category, entity);
        } else {
            entity = mapper.toJpaEntity(category);
        }

        CategoryJpaEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> findByName(String name) {
        return jpaRepository.findByName(name)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Category> search(
            CategorySearchCriteria criteria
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

        Page<CategoryJpaEntity> page = jpaRepository.findAll(
                CategorySpecification.byCriteria(criteria),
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
    public boolean existsByName(String name) {
        return jpaRepository.existsByName(name);
    }
}