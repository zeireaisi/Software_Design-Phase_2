package org.example.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {
    private static final SecureRandom PASSWORD_RANDOM = new SecureRandom();
    private static final int PASSWORD_ITERATIONS = 65536;
    private static final int PASSWORD_SALT_BYTES = 16;
    private static final int PASSWORD_KEY_BITS = 256;

    private final String id;
    private final String username;
    private final String password;
    private final String email;
    private final String phone;
    private final UserRole role;
    private Address address;

    public User(String id, String username, String password, String email, String phone, UserRole role, Address address) {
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
        if (phone == null || !phone.trim().matches("\\+?[0-9]{10,15}")) {
            throw new IllegalArgumentException("A valid phone number is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        this.id = id;
        this.username = username.trim();
        this.password = hashPassword(password);
        this.email = email.trim();
        this.phone = phone.trim();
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

    public String getPhone() {
        return phone;
    }

    public UserRole getRole() {
        return role;
    }

    public Address getAddress() {
        return address;
    }

    public boolean matchesPassword(String rawPassword) {
        if (rawPassword == null) {
            return false;
        }
        return verifyPassword(rawPassword, password);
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

    private static String hashPassword(String rawPassword) {
        byte[] salt = new byte[PASSWORD_SALT_BYTES];
        PASSWORD_RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, PASSWORD_ITERATIONS);
        Base64.Encoder encoder = Base64.getEncoder();
        return PASSWORD_ITERATIONS + ":" + encoder.encodeToString(salt) + ":" + encoder.encodeToString(hash);
    }

    private static boolean verifyPassword(String rawPassword, String stored) {
        String[] parts = stored.split(":");
        if (parts.length != 3) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = pbkdf2(rawPassword.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(actual, expected);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] rawPassword, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(rawPassword, salt, iterations, PASSWORD_KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Could not hash password", ex);
        }
    }
}
