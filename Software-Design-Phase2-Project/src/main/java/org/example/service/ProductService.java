package org.example.service;

import org.example.model.Product;
import org.example.repository.ProductRepository;
import org.example.repository.memory.InMemoryProductRepository;
import org.example.service.api.ProductCatalog;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Coordinates product operations while delegating storage to ProductRepository. */
public class ProductService implements ProductCatalog {
    private final ProductRepository products;
    private final AtomicInteger nextId = new AtomicInteger(1);
    public ProductService() { this(new InMemoryProductRepository()); }
    public ProductService(ProductRepository products) { this.products = products; }
    public Product addProduct(String name, String description, double price, int stock, String category) {
        Product product = new Product("P" + nextId.getAndIncrement(), name, description, price, stock, category);
        products.save(product);
        return product;
    }
    public List<Product> listProducts() { return products.findAll(); }
    @Override public Product findById(String id) {
        return products.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }
}
