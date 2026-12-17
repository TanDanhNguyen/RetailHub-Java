
package com.retailhub.application.port.output.repository;

import com.retailhub.application.dto.query.product.ProductSearchCriteria;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(Long id);

    Optional<Product> findBySku(String sku);

    PageResult<Product> search(ProductSearchCriteria criteria);

    boolean existsBySku(String sku);
}
