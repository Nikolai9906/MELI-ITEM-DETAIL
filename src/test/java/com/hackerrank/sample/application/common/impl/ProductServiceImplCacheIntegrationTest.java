package com.hackerrank.sample.application.common.impl;

import com.hackerrank.sample.application.Application;
import com.hackerrank.sample.application.common.IProductService;
import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.infrastructure.repository.common.relational.IProductRelationalDB;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.SimpleKey;

import java.math.BigDecimal;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;

@SpringBootTest(classes = Application.class)
class ProductServiceImplCacheIntegrationTest {

    @Autowired
    private IProductService productService;

    @SpyBean
    private IProductRelationalDB productRepository;

    @Autowired
    private CacheManager cacheManager;

    private static final SimpleKey ALL_PRODUCTS_KEY =
            new SimpleKey(null, null, null, 0, 10);

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        cacheManager.getCacheNames()
                .forEach(name ->
                        Objects.requireNonNull(cacheManager.getCache(name)).clear());
    }

    @Test
    void getProductById_shouldHitRepositoryOnceThanksToCache() {
        // given
        ProductRelationalDB saved = productRepository.save(
                ProductRelationalDB.builder()
                        .name("TV")
                        .category("ELECTRONICS")
                        .price(new BigDecimal("1000.00"))
                        .build()
        );
        String id = saved.getId();

        // when
        productService.getProductById(id);
        productService.getProductById(id);

        // then
        Mockito.verify(productRepository, times(1)).findById(id);

        Cache productsById = cacheManager.getCache("productsById");
        assertThat(productsById).isNotNull();
        assertThat(productsById.get(id)).isNotNull();
    }

    @Test
    void getAllProducts_shouldHitRepositoryOnceThanksToCache() {
        // given
        productRepository.save(
                ProductRelationalDB.builder()
                        .name("TV")
                        .category("ELECTRONICS")
                        .price(new BigDecimal("1000.00"))
                        .build()
        );

        // when
        productService.getAllProducts(null, null, null, 0, 10);
        productService.getAllProducts(null, null, null, 0, 10);

        // then
        Mockito.verify(productRepository, times(1)).findAll();

        Cache productsCache = cacheManager.getCache("products");
        assertThat(productsCache).isNotNull();
        assertThat(productsCache.get(ALL_PRODUCTS_KEY)).isNotNull();
    }

    @Test
    void createProduct_shouldEvictCaches() {
        // given:
        ProductRelationalDB saved = productRepository.save(
                ProductRelationalDB.builder()
                        .name("Book")
                        .category("BOOKS")
                        .price(new BigDecimal("20.00"))
                        .build()
        );
        String id = saved.getId();

        productService.getProductById(id);
        productService.getAllProducts(null, null, null, 0, 10);

        Cache products = cacheManager.getCache("products");
        Cache productsById = cacheManager.getCache("productsById");
        assertThat(products).isNotNull();
        assertThat(productsById).isNotNull();
        assertThat(products.get(ALL_PRODUCTS_KEY)).isNotNull();
        assertThat(productsById.get(id)).isNotNull();

        // when:
        Product newProduct = Product.builder()
                .name("New TV")
                .category(Category.ELECTRONICS)
                .price(new BigDecimal("1500.00"))
                .build();

        productService.createProduct(newProduct);

        // then:
        assertThat(products.get(ALL_PRODUCTS_KEY)).isNull();
        assertThat(productsById.get(id)).isNull();
    }

    @Test
    void deleteProductById_shouldEvictCaches() {
        // given
        ProductRelationalDB saved = productRepository.save(
                ProductRelationalDB.builder()
                        .name("Old TV")
                        .category("ELECTRONICS")
                        .price(new BigDecimal("500.00"))
                        .build()
        );
        String id = saved.getId();

        productService.getProductById(id);
        productService.getAllProducts(null, null, null, 0, 10);

        Cache products = cacheManager.getCache("products");
        Cache productsById = cacheManager.getCache("productsById");
        assertThat(products).isNotNull();
        assertThat(productsById).isNotNull();
        assertThat(products.get(ALL_PRODUCTS_KEY)).isNotNull();
        assertThat(productsById.get(id)).isNotNull();

        // when
        productService.deleteProductById(id);

        // then
        assertThat(products.get(ALL_PRODUCTS_KEY)).isNull();
        assertThat(productsById.get(id)).isNull();
    }
}