package com.retailhub.infrastructure.persistence.specification;

import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<ProductJpaEntity> byCriteria(
            ProductSearchCriteria criteria
    ) {
        return (root, query, builder) -> {

            var predicates = builder.conjunction();

            if (criteria.categoryId() != null) {
                predicates = builder.and(
                        predicates,
                        builder.equal(
                                root.get("category").get("id"),
                                criteria.categoryId()
                        )
                );
            }

            if (criteria.active() != null) {
                predicates = builder.and(
                        predicates,
                        builder.equal(
                                root.get("active"),
                                criteria.active()
                        )
                );
            }

            if (criteria.minPrice() != null) {
                predicates = builder.and(
                        predicates,
                        builder.greaterThanOrEqualTo(
                                root.get("price"),
                                criteria.minPrice()
                        )
                );
            }

            if (criteria.maxPrice() != null) {
                predicates = builder.and(
                        predicates,
                        builder.lessThanOrEqualTo(
                                root.get("price"),
                                criteria.maxPrice()
                        )
                );
            }

            return predicates;
        };
    }
}