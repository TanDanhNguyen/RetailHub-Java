package com.retailhub.application.mapper;

import com.retailhub.application.dto.response.product.ProductResponse;
import com.retailhub.domain.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductApplicationMapper {

    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }

        return new ProductResponse(
                product.getId(),
                product.getCategoryId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice().amount(),
                product.getPrice().currency().getCurrencyCode(),
                product.getStockQuantity(),
                product.isActive()
        );
    }
}