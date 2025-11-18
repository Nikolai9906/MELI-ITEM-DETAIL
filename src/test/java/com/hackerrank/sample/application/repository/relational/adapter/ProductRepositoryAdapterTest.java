package com.hackerrank.sample.application.repository.relational.adapter;

import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductRepositoryAdapterTest {

    @Test
    void toDBModel_shouldMapDomainToEntity() {
        // given
        Product domain = Product.builder()
                .id("id-1")
                .name("Shirt")
                .category(Category.CLOTHING)
                .price(new BigDecimal("99.99"))
                .build();

        // when
        ProductRelationalDB entity = ProductAdapter.toDBModel(domain);

        // then
        assertThat(entity.getId()).isEqualTo("id-1");
        assertThat(entity.getName()).isEqualTo("Shirt");
        assertThat(entity.getCategory()).isEqualTo("CLOTHING");
        assertThat(entity.getPrice()).isEqualByComparingTo("99.99");
    }

    @Test
    void toDomainModel_shouldMapEntityToDomain() {
        // given
        ProductRelationalDB entity = ProductRelationalDB.builder()
                .id("id-1")
                .name("TV")
                .category("ELECTRONICS")
                .price(new BigDecimal("1500.00"))
                .build();

        // when
        Product domain = ProductAdapter.toDomainModel(entity);

        // then
        assertThat(domain.getId()).isEqualTo("id-1");
        assertThat(domain.getName()).isEqualTo("TV");
        assertThat(domain.getCategory()).isEqualTo(Category.ELECTRONICS);
        assertThat(domain.getPrice()).isEqualByComparingTo("1500.00");
    }

    @Test
    void toDomainModel_shouldHandleNullCategory() {
        // given
        ProductRelationalDB entity = ProductRelationalDB.builder()
                .id("id-1")
                .name("TV")
                .category(null)
                .price(new BigDecimal("1500.00"))
                .build();

        // when
        Product domain = ProductAdapter.toDomainModel(entity);

        // then
        assertThat(domain.getCategory()).isNull();
    }
}