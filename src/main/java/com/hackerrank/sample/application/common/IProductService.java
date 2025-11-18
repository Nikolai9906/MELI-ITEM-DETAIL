package com.hackerrank.sample.application.common;

import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for business operations around Model.
 */
public interface IProductService {

    Product deleteProductById(String id);

    Product createProduct(Product product);

    Product getProductById(String id);

    List<Product> getAllProducts(Category category, BigDecimal priceMin, BigDecimal priceMax, int sortBy, int sortOrder);
}
