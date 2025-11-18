package com.hackerrank.sample.infrastructure.repository.common.relational;

import com.hackerrank.sample.domain.common.Product;
import com.hackerrank.sample.infrastructure.repository.common.relational.model.ProductRelationalDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository abstraction for Model entity.
 * Follows the Repository Pattern.
 */
@Repository
public interface IProductRelationalDB extends JpaRepository<ProductRelationalDB, String> {
}
