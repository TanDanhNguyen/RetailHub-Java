package com.retailhub.infrastructure.persistence.specification;

import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.domain.Specification;

public final class CategorySpecification {

    private CategorySpecification() {
    }

    public static Specification<CategoryJpaEntity> byCriteria(
            CategorySearchCriteria criteria
    ) {
        return (root, query, builder) -> {

            var predicates = builder.conjunction();

            if (criteria.active() != null) {
                predicates = builder.and(
                        predicates,
                        builder.equal(
                                root.get("active"),
                                criteria.active()
                        )
                );
            }

            return predicates;
        };
    }
}