package service;

import data.Database;
import model.User;

public class AuthService {

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        for (User user : Database.users) {
            if (user.getUsername().equals(username) &&
                PasswordHasher.verify(password, user.getPasswordHash())) {
                return user;
            }
        }
        return null;
    }

    public boolean addUser(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()
                || !("user".equals(role) || "admin".equals(role))) {
            return false;
        }
        for (User user : Database.users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return false;
            }
        }
        Database.users.add(User.create(username, password, role));
        return true;
    }
}