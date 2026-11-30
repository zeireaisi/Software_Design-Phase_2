package org.example.service;

import org.example.model.Cart;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.service.api.ProductCatalog;
import org.example.service.api.UserAccess;
import java.util.HashMap;
import java.util.Map;

/** Owns shopping-cart state and cart-specific business rules. */
public class CartService {
    private final UserAccess users;
    private final ProductCatalog products;
    private final Map<String, Cart> cartsByUserId = new HashMap<>();
    private int nextCartId = 1;

    public CartService(UserAccess users, ProductCatalog products) {
        this.users = users;
        this.products = products;
    }
    public Cart viewCart(String userId) { users.findById(userId); return getOrCreate(userId); }
    public void addItem(String userId, String productId, int quantity) {
        Product product = products.findById(productId);
        if (!product.hasStock(quantity)) throw new IllegalStateException("Not enough stock for " + product.getName());
        Cart cart = getOrCreate(userId);
        int existing = cart.getItems().stream().filter(i -> i.getProductId().equals(productId))
                .mapToInt(OrderItem::getQuantity).findFirst().orElse(0);
        if (!product.hasStock(existing + quantity)) throw new IllegalStateException("Not enough stock for " + product.getName());
        cart.addItem(product, quantity);
    }
    public void removeItem(String userId, String productId) { getOrCreate(userId).removeItem(productId); }
    public void updateItem(String userId, String productId, int quantity) {
        if (quantity > 0) {
            Product product = products.findById(productId);
            if (!product.hasStock(quantity)) throw new IllegalStateException("Not enough stock for " + product.getName());
        }
        getOrCreate(userId).updateQuantity(productId, quantity);
    }
    public void clear(String userId) { getOrCreate(userId).clear(); }
    private Cart getOrCreate(String userId) {
        users.findById(userId);
        return cartsByUserId.computeIfAbsent(userId, id -> new Cart("C" + nextCartId++, id));
    }
}
