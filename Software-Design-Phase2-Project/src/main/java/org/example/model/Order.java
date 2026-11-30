package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private final Address shippingAddress;
    private final double total;
    private final LocalDateTime createdAt;
    private OrderStatus status;

    public Order(String id, String userId, List<OrderItem> items, Address shippingAddress) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order id is required");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User id is required");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        if (shippingAddress == null) {
            throw new IllegalArgumentException("Shipping address is required");
        }
        this.id = id;
        this.userId = userId;
        this.items = List.copyOf(items);
        this.shippingAddress = shippingAddress;
        this.total = items.stream().mapToDouble(OrderItem::getSubtotal).sum();
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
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

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public double getTotal() {
        return total;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    public boolean belongsTo(String otherUserId) {
        return userId.equals(otherUserId);
    }

    public void markPaid() {
        requirePending("pay");
        this.status = OrderStatus.PAID;
    }

    public void cancel() {
        requirePending("cancel");
        this.status = OrderStatus.CANCELLED;
    }

    private void requirePending(String action) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Cannot " + action + " an order with status " + status);
        }
    }
}
