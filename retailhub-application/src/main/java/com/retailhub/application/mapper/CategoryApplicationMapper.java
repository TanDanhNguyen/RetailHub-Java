package com.retailhub.application.mapper;

import com.retailhub.application.dto.response.category.CategoryResponse;
import com.retailhub.domain.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryApplicationMapper {

    public CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive()
        );
    }
}