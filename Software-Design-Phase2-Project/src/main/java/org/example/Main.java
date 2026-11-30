package org.example;

import org.example.cli.ConsoleApp;
import org.example.model.Address;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.UserService;

public class Main {
    public static void main(String[] args) {
        UserService userService = new UserService();
        ProductService productService = new ProductService();
        OrderService orderService = new OrderService(userService, productService);

        seed(userService, productService);
        new ConsoleApp(userService, productService, orderService).start();
    }

    private static void seed(UserService userService, ProductService productService) {
        userService.registerAdmin(
                "admin",
                "admin",
                "admin@shop.com",
                new Address("1 Admin Street", "Tehran", "10001", "Iran"));
        userService.register(
                "alice",
                "alice",
                "alice@shop.com",
                new Address("12 Main Street", "Tehran", "10002", "Iran"));

        productService.addProduct("Laptop", "14-inch notebook", 999.00, 5);
        productService.addProduct("Mouse", "Wireless mouse", 25.50, 20);
        productService.addProduct("Keyboard", "Mechanical keyboard", 79.00, 10);
        productService.addProduct("Headphones", "Noise-cancelling headset", 149.99, 8);
    }
}
