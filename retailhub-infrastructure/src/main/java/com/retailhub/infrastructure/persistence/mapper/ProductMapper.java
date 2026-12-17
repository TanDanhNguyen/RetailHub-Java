
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Product;
import com.retailhub.domain.valueobject.Money;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import com.retailhub.infrastructure.persistence.entity.ProductJpaEntity;

import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toDomain(ProductJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        Money price = Money.of(
                entity.getPrice(),
                entity.getCurrencyCode()
        );

        return Product.reconstitute(
                entity.getId(),
                entity.getCategory().getId(),
                entity.getSku(),
                entity.getName(),
                entity.getDescription(),
                price,
                entity.getStockQuantity(),
                entity.isActive()
        );
    }

    public ProductJpaEntity toJpaEntity(
            Product product,
            CategoryJpaEntity category
    ) {
        if (product == null || category == null) {
            throw new IllegalArgumentException(
                    "Product and Category must not be null"
            );
        }

        return new ProductJpaEntity(
                category,
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice().amount(),
                product.getPrice().currency().getCurrencyCode(),
                product.getStockQuantity(),
                product.isActive()
        );
    }

    public void updateJpaEntity(
            Product product,
            ProductJpaEntity entity,
            CategoryJpaEntity category
    ) {
        if (product == null || entity == null || category == null) {
            throw new IllegalArgumentException(
                    "Product, JPA entity and Category must not be null"
            );
        }

        entity.update(
                category,
                product.getName(),
                product.getDescription(),
                product.getPrice().amount(),
                product.getPrice().currency().getCurrencyCode(),
                product.getStockQuantity(),
                product.isActive()
        );
    }
}
