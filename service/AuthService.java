package service;

import data.Database;
import model.User;

public class AuthService {

    public User login(String username, String password) {
        for (User user : Database.users) {
            if (user.getUsername().equals(username) &&
                user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public boolean addUser(String username, String password, String role) {
        for (User user : Database.users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return false;
            }
        }
        Database.users.add(new User(username, password, role));
        return true;
    }
}