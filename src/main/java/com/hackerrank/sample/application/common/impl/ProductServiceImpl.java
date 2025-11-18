package com.hackerrank.sample.application.common.impl;

import com.hackerrank.sample.application.common.IProductService;
import com.hackerrank.sample.application.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.application.repository.relational.adapter.ProductAdapter;
import com.hackerrank.sample.domain.common.Category;
import com.hackerrank.sample.domain.common.Product;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.hackerrank.sample.infrastructure.repository.common.relational.IProductRelationalDB;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Default implementation of ProductService.
 * SRP: business rules for Product aggregate.
 */
@AllArgsConstructor
@Service
public class ProductServiceImpl implements IProductService {
    private final IProductRelationalDB productRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"products", "productsById"}, allEntries = true)
    public Product deleteProductById(String id) {
        ProductRelationalDB product = productRepository.findById(id).orElseThrow(() -> new NoSuchResourceFoundException("No product with given id found."));
        productRepository.delete(product);
        return ProductAdapter.toDomainModel(product);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"products", "productsById"}, allEntries = true)
    public Product createProduct(Product product) {
        ProductRelationalDB productRelationalDB = ProductAdapter.toDBModel(product);
        return ProductAdapter.toDomainModel(productRepository.save(productRelationalDB));
    }

    @Override
    @Transactional
    @Cacheable(value = "productsById", key = "#id")
    public Product getProductById(String id) {
        ProductRelationalDB product = productRepository.findById(id).orElseThrow(() -> new NoSuchResourceFoundException("No product with given id found."));
        return ProductAdapter.toDomainModel(product);
    }

    @Override
    @Transactional
    @Cacheable("products")
    public List<Product> getAllProducts(Category category, BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        List<ProductRelationalDB> products = productRepository.findAll();
        List<Product> filtered = products.stream()
                .map(ProductAdapter::toDomainModel)
                .sorted(Comparator.comparing(Product::getPrice))
                .filter(p -> category == null || p.getCategory() == category)
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .toList();

        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());
        if (fromIndex >= toIndex) {
            return List.of();
        }
        return filtered.subList(fromIndex, toIndex);
    }
}
