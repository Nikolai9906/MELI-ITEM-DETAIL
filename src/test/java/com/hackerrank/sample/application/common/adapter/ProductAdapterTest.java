package com.hackerrank.sample.application.common.adapter;

import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.presentation.common.dto.ProductRequestDTO;
import com.hackerrank.sample.presentation.common.dto.ProductResponseDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductAdapterTest {

    @Test
    void toEntity_shouldMapAllFieldsCorrectly() {
        // given
        ProductRequestDTO dto = ProductRequestDTO.builder()
                .name("Laptop")
                .category("ELECTRONICS")
                .price(new BigDecimal("1999.99"))
                .build();

        // when
        Product result = ProductAdapter.toEntity(dto);

        // then
        assertThat(result.getId()).isNull(); // no viene del DTO
        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getCategory()).isEqualTo(Category.ELECTRONICS);
        assertThat(result.getPrice()).isEqualByComparingTo("1999.99");
    }

    @Test
    void toDTO_shouldMapAllFieldsCorrectly() {
        // given
        Product product = Product.builder()
                .id("123")
                .name("Book")
                .category(Category.BOOKS)
                .price(new BigDecimal("25.50"))
                .build();

        // when
        ProductResponseDTO dto = ProductAdapter.toDTO(product);

        // then
        assertThat(dto.id()).isEqualTo("123");
        assertThat(dto.name()).isEqualTo("Book");
        assertThat(dto.category()).isEqualTo("BOOKS");
        assertThat(dto.price()).isEqualByComparingTo("25.50");
    }

    @Test
    void toDTO_shouldHandleNullCategory() {
        // given
        Product product = Product.builder()
                .id("123")
                .name("Book")
                .category(null)
                .price(new BigDecimal("10.00"))
                .build();

        // when
        ProductResponseDTO dto = ProductAdapter.toDTO(product);

        // then
        assertThat(dto.category()).isNull();
    }
}