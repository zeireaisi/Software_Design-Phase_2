package org.example.repository;

import org.example.model.Product;
import java.util.List;
import java.util.Optional;

/** Persistence contract for product data. */
public interface ProductRepository {
    void save(Product product);
    Optional<Product> findById(String id);
    List<Product> findAll();
}
