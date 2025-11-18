package com.hackerrank.sample.application.common.adapter;

import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.presentation.common.dto.ProductRequestDTO;
import com.hackerrank.sample.presentation.common.dto.ProductResponseDTO;
import com.hackerrank.sample.domain.common.Product;
import jakarta.validation.Valid;

/**
 * Mapper (Adapter) between domain entity and DTOs.
 * SRP: mapping responsibilities only.
 */
public class ProductAdapter {
    public static Product toEntity(@Valid ProductRequestDTO productRequestDTO) {
        return Product.builder()
                .name(productRequestDTO.name())
                .category(Category.getEnum(productRequestDTO.category()))
                .price(productRequestDTO.price())
                .build();
    }

    public static ProductResponseDTO toDTO(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .category(product.getCategory() == null ? null : product.getCategory().name())
                .price(product.getPrice())
                .build();
    }
}
