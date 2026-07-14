package model;

import service.PasswordHasher;

public class User {

    private String username;
    private String passwordHash;
    private String role;

    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    /**
     * Creates a user from a plaintext password, storing only its salted hash.
     */
    public static User create(String username, String rawPassword, String role) {
        return new User(username, PasswordHasher.hash(rawPassword), role);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }
}
