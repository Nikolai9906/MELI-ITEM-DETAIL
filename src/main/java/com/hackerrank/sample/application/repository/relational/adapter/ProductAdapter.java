package com.hackerrank.sample.application.repository.relational.adapter;

import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;

public class ProductAdapter {
    public static ProductRelationalDB toDBModel(Product product) {
        return ProductRelationalDB.builder()
                .id(product.getId())
                .name(product.getName())
                .category(product.getCategory() == null ? null : product.getCategory().name())
                .price(product.getPrice())
                .build();
    }

    public static Product toDomainModel(ProductRelationalDB productRelationalDB) {
        return Product.builder()
                .id(productRelationalDB.getId())
                .name(productRelationalDB.getName())
                .category(productRelationalDB.getCategory() == null ? null : Category.getEnum(productRelationalDB.getCategory()))
                .price(productRelationalDB.getPrice())
                .build();
    }
}
