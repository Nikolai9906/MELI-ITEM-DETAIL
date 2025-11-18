package com.hackerrank.sample.application.common.impl;

import com.hackerrank.sample.application.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.infrastructure.repository.common.relational.IProductRelationalDB;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private IProductRelationalDB productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductRelationalDB entity1;
    private ProductRelationalDB entity2;

    @BeforeEach
    void setUp() {
        entity1 = ProductRelationalDB.builder()
                .id("1")
                .name("TV")
                .category("ELECTRONICS")
                .price(new BigDecimal("1000.00"))
                .build();

        entity2 = ProductRelationalDB.builder()
                .id("2")
                .name("Book")
                .category("BOOKS")
                .price(new BigDecimal("20.00"))
                .build();
    }

    @Test
    void deleteProductById_whenExists_shouldDeleteAndReturnDomainProduct() {
        // given
        when(productRepository.findById("1")).thenReturn(Optional.of(entity1));

        // when
        Product result = productService.deleteProductById("1");

        // then
        assertThat(result.getId()).isEqualTo("1");
        verify(productRepository).delete(entity1);
    }

    @Test
    void deleteProductById_whenNotFound_shouldThrowException() {
        // given
        when(productRepository.findById("unknown")).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> productService.deleteProductById("unknown"))
                .isInstanceOf(NoSuchResourceFoundException.class)
                .hasMessageContaining("No product with given id found.");
    }

    @Test
    void createProduct_shouldPersistAndReturnDomainProduct() {
        // given
        Product domain = Product.builder()
                .id(null)
                .name("New TV")
                .category(Category.ELECTRONICS)
                .price(new BigDecimal("1500.00"))
                .build();

        ProductRelationalDB savedEntity = ProductRelationalDB.builder()
                .id("generated-id")
                .name("New TV")
                .category("ELECTRONICS")
                .price(new BigDecimal("1500.00"))
                .build();

        when(productRepository.save(any(ProductRelationalDB.class))).thenReturn(savedEntity);

        // when
        Product result = productService.createProduct(domain);

        // then
        ArgumentCaptor<ProductRelationalDB> captor = ArgumentCaptor.forClass(ProductRelationalDB.class);
        verify(productRepository).save(captor.capture());

        ProductRelationalDB toSave = captor.getValue();
        assertThat(toSave.getName()).isEqualTo("New TV");
        assertThat(toSave.getCategory()).isEqualTo("ELECTRONICS");

        assertThat(result.getId()).isEqualTo("generated-id");
        assertThat(result.getPrice()).isEqualByComparingTo("1500.00");
    }

    @Test
    void getProductById_whenExists_shouldReturnDomainProduct() {
        // given
        when(productRepository.findById("1")).thenReturn(Optional.of(entity1));

        // when
        Product result = productService.getProductById("1");

        // then
        assertThat(result.getName()).isEqualTo("TV");
        assertThat(result.getCategory()).isEqualTo(Category.ELECTRONICS);
    }

    @Test
    void getProductById_whenNotFound_shouldThrowException() {
        // given
        when(productRepository.findById("1")).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> productService.getProductById("1"))
                .isInstanceOf(NoSuchResourceFoundException.class);
    }

    @Test
    void getAllProducts_shouldApplyFiltersAndPagination() {
        // given
        ProductRelationalDB entity3 = ProductRelationalDB.builder()
                .id("3")
                .name("Another TV")
                .category("ELECTRONICS")
                .price(new BigDecimal("2000.00"))
                .build();

        when(productRepository.findAll()).thenReturn(List.of(entity1, entity2, entity3));

        // when:
        List<Product> result = productService.getAllProducts(
                Category.ELECTRONICS,
                new BigDecimal("1000.00"),
                null,
                0,
                10
        );

        // then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Product::getName)
                .containsExactly("TV", "Another TV");
    }

    @Test
    void getAllProducts_whenPageOutOfRange_shouldReturnEmptyList() {
        when(productRepository.findAll()).thenReturn(List.of(entity1, entity2));

        List<Product> result = productService.getAllProducts(
                null, null, null,
                10, 10
        );

        assertThat(result).isEmpty();
    }
}