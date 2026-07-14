package data;

import java.util.ArrayList;
import java.util.List;
import model.Booking;
import model.Room;
import model.User;

public class Database {

    public static final List<User> users = new ArrayList<>();
    public static final List<Room> rooms = new ArrayList<>();
    public static final List<Booking> bookings = new ArrayList<>();

    static {
        String adminPassword = System.getenv().getOrDefault("APP_ADMIN_PASSWORD", "1234");
        String userPassword = System.getenv().getOrDefault("APP_USER_PASSWORD", "1234");

        users.add(User.create("admin", adminPassword, "admin"));
        users.add(User.create("user", userPassword, "user"));

        rooms.add(new Room("Room A", 10));
        rooms.add(new Room("Room B", 8));
        rooms.add(new Room("Room C", 12));
    }
}