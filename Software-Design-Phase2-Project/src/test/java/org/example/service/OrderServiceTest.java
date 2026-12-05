package org.example.service;

import org.example.model.Address;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    private UserService users;
    private ProductService products;
    private OrderService orders;
    private User customer;
    private Product product;

    @BeforeEach void setUp() {
        users = new UserService();
        products = new ProductService();
        orders = new OrderService(users, products);
        customer = users.register("sam", "pass", "sam@example.com", "09120000003",
                new Address("1 Main Street", "Tehran", "12345", "Iran"));
        product = products.addProduct("Book", "A sample book", 12.50, 5, "Books");
    }

    @Test void checkoutCreatesOrderAndReducesStock() {
        orders.addToCart(customer.getId(), product.getId(), 2);
        Order order = orders.checkout(customer.getId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(3, product.getStock());
        assertTrue(orders.viewCart(customer.getId()).isEmpty());
    }

    @Test void checkoutRejectsAnEmptyCart() {
        assertThrows(IllegalStateException.class, () -> orders.checkout(customer.getId()));
    }

    @Test void cancellingPendingOrderRestoresStock() {
        orders.addToCart(customer.getId(), product.getId(), 2);
        Order order = orders.checkout(customer.getId());
        orders.cancelOrder(customer.getId(), order.getId());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(5, product.getStock());
    }

    @Test void payingPendingOrderChangesItsStatus() {
        orders.addToCart(customer.getId(), product.getId(), 1);
        Order order = orders.checkout(customer.getId());
        orders.payOrder(customer.getId(), order.getId());
        assertEquals(OrderStatus.PAID, order.getStatus());
    }
}
