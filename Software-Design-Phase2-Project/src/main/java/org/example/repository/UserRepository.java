package org.example.repository;

import org.example.model.User;
import java.util.Optional;

/** Persistence contract for user data. */
public interface UserRepository {
    void save(User user);
    Optional<User> findById(String id);
    Optional<User> findByUsername(String normalizedUsername);
    Optional<User> findByPhone(String phone);
}
