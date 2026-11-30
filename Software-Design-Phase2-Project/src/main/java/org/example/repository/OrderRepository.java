package org.example.repository;

import org.example.model.Order;
import java.util.List;
import java.util.Optional;

/** Persistence contract for order data. */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String id);
    List<Order> findAll();
}
