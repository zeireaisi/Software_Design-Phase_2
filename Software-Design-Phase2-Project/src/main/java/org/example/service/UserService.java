package org.example.service;

import org.example.model.Address;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.repository.UserRepository;
import org.example.repository.memory.InMemoryUserRepository;
import org.example.service.api.UserAccess;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/** Coordinates user registration and authentication. Storage is delegated to UserRepository. */
public class UserService implements UserAccess {
    private final UserRepository users;
    private final AtomicInteger nextId = new AtomicInteger(1);

    public UserService() { this(new InMemoryUserRepository()); }
    public UserService(UserRepository users) { this.users = users; }

    public User register(String username, String password, String email, String phone, Address address) {
        return createUser(username, password, email, phone, UserRole.CUSTOMER, address);
    }
    public User registerAdmin(String username, String password, String email, String phone, Address address) {
        return createUser(username, password, email, phone, UserRole.ADMIN, address);
    }
    public User login(String username, String password) {
        User user = users.findByUsername(normalize(username)).orElse(null);
        if (user == null || !user.matchesPassword(password))
            throw new IllegalArgumentException("Invalid username or password");
        return user;
    }
    @Override public User findById(String id) {
        return users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }
    public User findByUsername(String username) {
        return users.findByUsername(normalize(username))
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }
    private User createUser(String username, String password, String email, String phone, UserRole role, Address address) {
        String key = normalize(username);
        if (key.isEmpty()) throw new IllegalArgumentException("Username is required");
        if (users.findByUsername(key).isPresent()) throw new IllegalArgumentException("Username already exists");
        String normalizedPhone = phone == null ? "" : phone.trim();
        if (users.findByPhone(normalizedPhone).isPresent()) throw new IllegalArgumentException("Phone number already exists");
        User user = new User("U" + nextId.getAndIncrement(), username, password, email, phone, role, address);
        users.save(user);
        return user;
    }
    private static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
