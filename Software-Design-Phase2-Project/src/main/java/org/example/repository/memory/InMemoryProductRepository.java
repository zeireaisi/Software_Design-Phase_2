package org.example.repository.memory;

import org.example.model.Product;
import org.example.repository.ProductRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Map-based product storage for the current in-memory application. */
public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> products = new LinkedHashMap<>();
    public void save(Product product) { products.put(product.getId(), product); }
    public Optional<Product> findById(String id) { return Optional.ofNullable(products.get(id)); }
    public List<Product> findAll() { return new ArrayList<>(products.values()); }
}
