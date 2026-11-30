package org.example.repository.memory;

import org.example.model.Order;
import org.example.repository.OrderRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Map-based order storage for the current in-memory application. */
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new LinkedHashMap<>();
    public void save(Order order) { orders.put(order.getId(), order); }
    public Optional<Order> findById(String id) { return Optional.ofNullable(orders.get(id)); }
    public List<Order> findAll() { return new ArrayList<>(orders.values()); }
}
