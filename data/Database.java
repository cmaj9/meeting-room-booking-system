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
        users.add(new User("admin", "1234", "admin"));
        users.add(new User("user", "1234", "user"));

        rooms.add(new Room("Room A", 10));
        rooms.add(new Room("Room B", 8));
        rooms.add(new Room("Room C", 12));
    }
}