package service;

import data.Database;
import model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomServiceTest {

    private final RoomService roomService = new RoomService();

    @BeforeEach
    void setUp() {
        Database.rooms.clear();
        Database.rooms.add(new Room("Room A", 10));
        Database.rooms.add(new Room("Room B", 8));
    }

    @Test
    void getRoomsReturnsDatabaseRooms() {
        assertSame(Database.rooms, roomService.getRooms());
    }

    @Test
    void getRoomNamesPreservesRoomOrder() {
        assertEquals(List.of("Room A", "Room B"), roomService.getRoomNames());
    }

    @Test
    void addRoomAddsUniqueNameAndRejectsCaseInsensitiveDuplicate() {
        assertTrue(roomService.addRoom("Room C", 12));
        assertFalse(roomService.addRoom("room c", 20));

        Room added = Database.rooms.get(2);
        assertEquals("Room C", added.getName());
        assertEquals(12, added.getCapacity());
    }

    @Test
    void updateRoomChangesExistingRoom() {
        assertTrue(roomService.updateRoom("room a", "Main Room", 16));

        Room updated = Database.rooms.get(0);
        assertEquals("Main Room", updated.getName());
        assertEquals(16, updated.getCapacity());
    }

    @Test
    void updateRoomRejectsDuplicateNameAndMissingRoom() {
        assertFalse(roomService.updateRoom("Room A", "room b", 20));
        assertFalse(roomService.updateRoom("Missing", "New Room", 20));

        assertEquals(List.of("Room A", "Room B"), roomService.getRoomNames());
    }

    @Test
    void deleteRoomIsCaseInsensitiveAndReportsWhetherRoomExisted() {
        assertTrue(roomService.deleteRoom("room a"));
        assertFalse(roomService.deleteRoom("missing"));

        assertEquals(List.of("Room B"), roomService.getRoomNames());
    }
}
