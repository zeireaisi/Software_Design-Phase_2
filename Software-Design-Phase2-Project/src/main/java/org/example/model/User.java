package org.example.model;

public class User {
    private final String id;
    private final String username;
    private final String password;
    private final String email;
    private final UserRole role;
    private Address address;

    public User(String id, String username, String password, String email, UserRole role, Address address) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("User id is required");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("A valid email is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        this.id = id;
        this.username = username.trim();
        this.password = password;
        this.email = email.trim();
        this.role = role;
        this.address = address;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public Address getAddress() {
        return address;
    }

    public boolean matchesPassword(String rawPassword) {
        return password.equals(rawPassword);
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean hasAddress() {
        return address != null;
    }

    public void changeAddress(Address newAddress) {
        if (newAddress == null) {
            throw new IllegalArgumentException("Address is required");
        }
        this.address = newAddress;
    }
}
