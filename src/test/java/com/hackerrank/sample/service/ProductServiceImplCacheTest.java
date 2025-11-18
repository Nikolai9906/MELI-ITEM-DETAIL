package com.hackerrank.sample.service;

import com.hackerrank.sample.application.Application;
import com.hackerrank.sample.application.common.IProductService;
import com.hackerrank.sample.application.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.infrastructure.repository.common.relational.IProductRelationalDB;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(
        classes = Application.class
)
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=never"
})
@ActiveProfiles("test")
class ProductServiceImplCacheTest {

    @Autowired
    private IProductService productService;

    @MockBean
    private IProductRelationalDB productRepository;

    @Test
    void getProductById_shouldUseCacheOnSecondCall() {
        String id = "1";
        ProductRelationalDB entity = ProductRelationalDB.builder()
                .id(id)
                .name("Laptop")
                .category("ELECTRONICS")
                .price(new BigDecimal("2000.00"))
                .build();

        when(productRepository.findById(id)).thenReturn(Optional.of(entity));

        productService.getProductById(id);
        productService.getProductById(id);

        verify(productRepository, times(1)).findById(id);
    }

    @Test
    void getAllProducts_shouldUseCacheOnSecondCall() {
        ProductRelationalDB p1 = ProductRelationalDB.builder()
                .id("1")
                .name("TV")
                .category("ELECTRONICS")
                .price(new BigDecimal("1000.00"))
                .build();

        ProductRelationalDB p2 = ProductRelationalDB.builder()
                .id("2")
                .name("Book")
                .category("BOOKS")
                .price(new BigDecimal("20.00"))
                .build();

        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        productService.getAllProducts(null, null, null, 0, 10);
        productService.getAllProducts(null, null, null, 0, 10);

        verify(productRepository, times(1)).findAll();
    }

    @Test
    void deleteProductById_shouldEvictCacheForProductById() {
        String id = "99";

        ProductRelationalDB entity = ProductRelationalDB.builder()
                .id(id)
                .name("Old TV")
                .category("ELECTRONICS")
                .price(new BigDecimal("500.00"))
                .build();

        when(productRepository.findById(id))
                .thenReturn(Optional.of(entity))
                .thenReturn(Optional.of(entity))
                .thenReturn(Optional.empty());

        doNothing().when(productRepository).delete(any(ProductRelationalDB.class));

        productService.getProductById(id);
        verify(productRepository, times(1)).findById(id);

        productService.deleteProductById(id);
        verify(productRepository, times(1)).delete(any(ProductRelationalDB.class));

        assertThrows(NoSuchResourceFoundException.class, () -> productService.getProductById(id));

        verify(productRepository, times(3)).findById(id);
    }

    @Test
    void deleteProductById_shouldEvictCacheForAllProducts() {
        String id = "123";

        ProductRelationalDB entity = ProductRelationalDB.builder()
                .id(id)
                .name("Something")
                .category("ELECTRONICS")
                .price(new BigDecimal("100.00"))
                .build();

        when(productRepository.findAll())
                .thenReturn(List.of(entity))
                .thenReturn(List.of());

        when(productRepository.findById(id)).thenReturn(Optional.of(entity));
        doNothing().when(productRepository).delete(any(ProductRelationalDB.class));

        productService.getAllProducts(null, null, null, 0, 10);
        verify(productRepository, times(1)).findAll();

        productService.deleteProductById(id);
        verify(productRepository, times(1)).delete(any(ProductRelationalDB.class));

        productService.getAllProducts(null, null, null, 0, 10);

        verify(productRepository, times(2)).findAll();
    }
}