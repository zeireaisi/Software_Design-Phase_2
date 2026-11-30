package org.example.service;

import org.example.model.Cart;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.repository.OrderRepository;
import org.example.repository.memory.InMemoryOrderRepository;
import org.example.service.api.UserAccess;
import org.example.service.api.ProductCatalog;
import org.example.service.api.PaymentProcessor;

import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final UserAccess userService;
    private final ProductCatalog productService;
    private final OrderRepository orders;
    private final CartService cartService;
    private final PaymentProcessor paymentProcessor;
    private int nextOrderId = 1;

    public OrderService(UserAccess userService, ProductCatalog productService) {
        this(userService, productService, new InMemoryOrderRepository(), new StatusOnlyPaymentProcessor());
    }

    public OrderService(UserAccess userService, ProductCatalog productService, OrderRepository orders) {
        this(userService, productService, orders, new StatusOnlyPaymentProcessor());
    }

    public OrderService(UserAccess userService, ProductCatalog productService,
                        OrderRepository orders, PaymentProcessor paymentProcessor) {
        this.userService = userService;
        this.productService = productService;
        this.orders = orders;
        this.paymentProcessor = paymentProcessor;
        this.cartService = new CartService(userService, productService);
    }

    public Cart viewCart(String userId) {
        return cartService.viewCart(userId);
    }

    public void addToCart(String userId, String productId, int quantity) {
        cartService.addItem(userId, productId, quantity);
    }

    public void removeFromCart(String userId, String productId) {
        cartService.removeItem(userId, productId);
    }

    public void updateCartItem(String userId, String productId, int quantity) {
        cartService.updateItem(userId, productId, quantity);
    }

    public void clearCart(String userId) {
        cartService.clear(userId);
    }

    public Order checkout(String userId) {
        User user = userService.findById(userId);
        Cart cart = cartService.viewCart(userId);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        if (!user.hasAddress()) {
            throw new IllegalStateException("Please set a shipping address before checkout");
        }
        for (OrderItem item : cart.getItems()) {
            Product product = productService.findById(item.getProductId());
            if (!product.hasStock(item.getQuantity())) {
                throw new IllegalStateException("Not enough stock for " + product.getName());
            }
        }
        for (OrderItem item : cart.getItems()) {
            productService.findById(item.getProductId()).decreaseStock(item.getQuantity());
        }
        Order order = new Order(nextOrderId(), userId, cart.getItems(), user.getAddress());
        orders.save(order);
        cartService.clear(userId);
        return order;
    }

    public void payOrder(String userId, String orderId) {
        Order order = requireManageableOrder(userId, orderId);
        paymentProcessor.process(order);
    }

    public void cancelOrder(String userId, String orderId) {
        Order order = requireManageableOrder(userId, orderId);
        order.cancel();
        for (OrderItem item : order.getItems()) {
            productService.findById(item.getProductId()).increaseStock(item.getQuantity());
        }
    }

    public List<Order> listOrdersByUser(String userId) {
        userService.findById(userId);
        List<Order> result = new ArrayList<>();
        for (Order order : orders.findAll()) {
            if (order.belongsTo(userId)) {
                result.add(order);
            }
        }
        return result;
    }

    public List<Order> listAllOrders() {
        return orders.findAll();
    }

    public Order findOrder(String orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    private Order requireManageableOrder(String userId, String orderId) {
        User user = userService.findById(userId);
        Order order = findOrder(orderId);
        if (!order.belongsTo(userId) && !user.isAdmin()) {
            throw new IllegalStateException("You cannot manage this order");
        }
        return order;
    }

    private String nextOrderId() {
        return "O" + nextOrderId++;
    }
}
