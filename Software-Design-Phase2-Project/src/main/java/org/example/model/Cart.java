package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cart {
    private final String id;
    private final String userId;
    private final List<OrderItem> items = new ArrayList<>();

    public Cart(String id, String userId) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Cart id is required");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User id is required");
        }
        this.id = id;
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem existing = items.get(i);
            if (existing.getProductId().equals(product.getId())) {
                items.set(i, existing.withQuantity(existing.getQuantity() + quantity));
                return;
            }
        }
        items.add(new OrderItem(product.getId(), product.getName(), product.getPrice(), quantity));
    }

    public void removeItem(String productId) {
        boolean removed = items.removeIf(item -> item.getProductId().equals(productId));
        if (!removed) {
            throw new IllegalArgumentException("Product " + productId + " is not in the cart");
        }
    }

    public void updateQuantity(String productId, int quantity) {
        if (quantity == 0) {
            removeItem(productId);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem existing = items.get(i);
            if (existing.getProductId().equals(productId)) {
                items.set(i, existing.withQuantity(quantity));
                return;
            }
        }
        throw new IllegalArgumentException("Product " + productId + " is not in the cart");
    }

    public void clear() {
        items.clear();
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int itemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
}
