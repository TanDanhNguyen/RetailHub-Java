package com.retailhub.application.port.output.repository;

import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findById(Long id);

    Optional<Category> findByName(String name);

    PageResult<Category> search(CategorySearchCriteria criteria);

    boolean existsByName(String name);
}
