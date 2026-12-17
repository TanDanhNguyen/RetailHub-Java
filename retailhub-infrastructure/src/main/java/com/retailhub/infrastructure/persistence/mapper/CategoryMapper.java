
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Category;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;

import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toDomain(CategoryJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Category.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.isActive()
        );
    }

    public CategoryJpaEntity toJpaEntity(Category category) {
        if (category == null) {
            return null;
        }

        return new CategoryJpaEntity(
                category.getName(),
                category.getDescription(),
                category.isActive()
        );
    }

    public void updateJpaEntity(
            Category category,
            CategoryJpaEntity entity
    ) {
        if (category == null || entity == null) {
            throw new IllegalArgumentException(
                    "Category and JPA entity must not be null"
            );
        }

        entity.update(
                category.getName(),
                category.getDescription(),
                category.isActive()
        );
    }
}
