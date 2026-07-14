package service;

import data.Database;
import model.Room;
import java.util.ArrayList;
import java.util.List;

public class RoomService {

    public List<Room> getRooms() {
        return Database.rooms;
    }

    public List<String> getRoomNames() {
        List<String> names = new ArrayList<>();
        for (Room room : Database.rooms) {
            names.add(room.getName());
        }
        return names;
    }

    public boolean addRoom(String name, int capacity) {
        if (name == null || name.trim().isEmpty() || capacity <= 0) {
            return false;
        }
        for (Room room : Database.rooms) {
            if (room.getName().equalsIgnoreCase(name)) {
                return false;
            }
        }
        Database.rooms.add(new Room(name, capacity));
        return true;
    }

    public boolean updateRoom(String oldName, String newName, int capacity) {
        if (newName == null || newName.trim().isEmpty() || capacity <= 0) {
            return false;
        }
        for (Room room : Database.rooms) {
            if (room.getName().equalsIgnoreCase(newName) && !room.getName().equalsIgnoreCase(oldName)) {
                return false;
            }
        }

        for (Room room : Database.rooms) {
            if (room.getName().equalsIgnoreCase(oldName)) {
                room.setName(newName);
                room.setCapacity(capacity);
                return true;
            }
        }
        return false;
    }

    public boolean deleteRoom(String name) {
        return Database.rooms.removeIf(room -> room.getName().equalsIgnoreCase(name));
    }
}