package org.example.cli;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.UserService;

import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final Scanner scanner;
    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    private User currentUser;

    public ConsoleApp(UserService userService, ProductService productService, OrderService orderService) {
        this.scanner = new Scanner(System.in);
        this.userService = userService;
        this.productService = productService;
        this.orderService = orderService;
    }

    public void start() {
        System.out.println("Welcome to Mini Shop");
        boolean running = true;
        while (running) {
            try {
                if (currentUser == null) {
                    running = showAuthMenu();
                } else {
                    showMainMenu();
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private boolean showAuthMenu() {
        System.out.println();
        System.out.println("=== Account ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("0. Exit");
        String choice = readLine("Choice: ");
        switch (choice) {
            case "1" -> login();
            case "2" -> register();
            case "0" -> {
                return false;
            }
            default -> System.out.println("Unknown option.");
        }
        return true;
    }

    private void showMainMenu() {
        System.out.println();
        System.out.println("=== Mini Shop | " + currentUser.getUsername() + " (" + currentUser.getRole() + ") ===");
        System.out.println("1. Browse products");
        System.out.println("2. View cart");
        System.out.println("3. Add to cart");
        System.out.println("4. Remove from cart");
        System.out.println("5. Checkout");
        System.out.println("6. My orders");
        System.out.println("7. Pay order");
        System.out.println("8. Cancel order");
        System.out.println("9. Update address");
        if (currentUser.isAdmin()) {
            System.out.println("A. Add product");
            System.out.println("B. All orders");
        }
        System.out.println("0. Logout");
        String choice = readLine("Choice: ").toUpperCase();
        switch (choice) {
            case "1" -> browseProducts();
            case "2" -> viewCart();
            case "3" -> addToCart();
            case "4" -> removeFromCart();
            case "5" -> checkout();
            case "6" -> myOrders();
            case "7" -> payOrder();
            case "8" -> cancelOrder();
            case "9" -> updateAddress();
            case "A" -> addProductAdmin();
            case "B" -> allOrdersAdmin();
            case "0" -> {
                currentUser = null;
                System.out.println("Logged out.");
            }
            default -> System.out.println("Unknown option.");
        }
    }

    private void login() {
        String username = readLine("Username: ");
        String password = readLine("Password: ");
        currentUser = userService.login(username, password);
        System.out.println("Logged in as " + currentUser.getUsername() + ".");
    }

    private void register() {
        String username = readLine("Username: ");
        String password = readLine("Password: ");
        String email = readLine("Email: ");
        String phone = readLine("Phone: ");
        Address address = readAddress();
        currentUser = userService.register(username, password, email, phone, address);
        System.out.println("Registered and logged in as " + currentUser.getUsername() + ".");
    }

    private void browseProducts() {
        List<Product> products = productService.listProducts();
        if (products.isEmpty()) {
            System.out.println("No products yet.");
            return;
        }
        System.out.printf("%-6s %-16s %-12s %10s %8s  %s%n", "ID", "Name", "Category", "Price", "Stock", "Description");
        for (Product product : products) {
            System.out.printf("%-6s %-16s %-12s %10.2f %8d  %s%n",
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getStock(),
                    product.getDescription());
        }
    }

    private void viewCart() {
        Cart cart = orderService.viewCart(currentUser.getId());
        printCart(cart);
    }

    private void addToCart() {
        browseProducts();
        String productId = readLine("Product id: ");
        int quantity = readInt("Quantity: ");
        orderService.addToCart(currentUser.getId(), productId, quantity);
        System.out.println("Added to cart.");
    }

    private void removeFromCart() {
        viewCart();
        String productId = readLine("Product id to remove: ");
        orderService.removeFromCart(currentUser.getId(), productId);
        System.out.println("Removed from cart.");
    }

    private void checkout() {
        Cart cart = orderService.viewCart(currentUser.getId());
        printCart(cart);
        if (cart.isEmpty()) {
            return;
        }
        String confirm = readLine("Place this order? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Checkout cancelled.");
            return;
        }
        Order order = orderService.checkout(currentUser.getId());
        System.out.println("Order " + order.getId() + " created with status " + order.getStatus()
                + ". Total: " + money(order.getTotal()));
    }

    private void myOrders() {
        printOrders(orderService.listOrdersByUser(currentUser.getId()));
    }

    private void payOrder() {
        myOrders();
        String orderId = readLine("Order id to pay: ");
        orderService.payOrder(currentUser.getId(), orderId);
        System.out.println("Order " + orderId + " is now PAID.");
    }

    private void cancelOrder() {
        myOrders();
        String orderId = readLine("Order id to cancel: ");
        orderService.cancelOrder(currentUser.getId(), orderId);
        System.out.println("Order " + orderId + " is now CANCELLED.");
    }

    private void updateAddress() {
        Address address = readAddress();
        currentUser.changeAddress(address);
        System.out.println("Address updated: " + address.format());
    }

    private void addProductAdmin() {
        requireAdmin();
        String name = readLine("Name: ");
        String description = readLine("Description: ");
        String category = readLine("Category: ");
        double price = readDouble("Price: ");
        int stock = readInt("Stock: ");
        Product product = productService.addProduct(name, description, price, stock, category);
        System.out.println("Added product " + product.getId() + " (" + product.getName() + ").");
    }

    private void allOrdersAdmin() {
        requireAdmin();
        printOrders(orderService.listAllOrders());
    }

    private Address readAddress() {
        String street = readLine("Street: ");
        String city = readLine("City: ");
        String zipCode = readLine("Zip code: ");
        String country = readLine("Country: ");
        return new Address(street, city, zipCode, country);
    }

    private void printCart(Cart cart) {
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        System.out.println("Cart " + cart.getId() + ":");
        for (OrderItem item : cart.getItems()) {
            System.out.printf("  %s  %s x%d  %s%n",
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    money(item.getSubtotal()));
        }
        System.out.println("Total: " + money(cart.calculateTotal()));
    }

    private void printOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            System.out.println("No orders.");
            return;
        }
        for (Order order : orders) {
            System.out.printf("%s  %s  %s  user=%s  items=%d%n",
                    order.getId(),
                    order.getStatus(),
                    money(order.getTotal()),
                    order.getUserId(),
                    order.getItems().size());
            for (OrderItem item : order.getItems()) {
                System.out.printf("    %s x%d%n", item.getProductName(), item.getQuantity());
            }
        }
    }

    private void requireAdmin() {
        if (currentUser == null || !currentUser.isAdmin()) {
            throw new IllegalStateException("Admin access required");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        String value = readLine(prompt);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a whole number");
        }
    }

    private double readDouble(String prompt) {
        String value = readLine(prompt);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a number");
        }
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }
}
