package org.example.repository.memory;

import org.example.model.User;
import org.example.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Map-based user storage for the current in-memory application. */
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> byId = new HashMap<>();
    private final Map<String, User> byUsername = new HashMap<>();
    public void save(User user) {
        byId.put(user.getId(), user);
        byUsername.put(user.getUsername().trim().toLowerCase(), user);
    }
    public Optional<User> findById(String id) { return Optional.ofNullable(byId.get(id)); }
    public Optional<User> findByUsername(String username) { return Optional.ofNullable(byUsername.get(username)); }
}
