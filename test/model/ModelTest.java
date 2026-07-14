package model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelTest {

    @Test
    void bookingExposesFieldsAndFormatsHistory() {
        Booking booking = new Booking(
                "Room A",
                LocalDate.of(2026, 7, 14),
                "09:00 - 10:00",
                "alice"
        );

        booking.setRoomName("Main Room");

        assertEquals("Main Room", booking.getRoomName());
        assertEquals(LocalDate.of(2026, 7, 14), booking.getDate());
        assertEquals("09:00 - 10:00", booking.getTime());
        assertEquals("alice", booking.getBookedBy());
        assertEquals(
                "alice | Main Room | 14/07/2026 | 09:00 - 10:00",
                booking.getHistoryText()
        );
    }

    @Test
    void roomExposesAndUpdatesFields() {
        Room room = new Room("Room A", 10);

        room.setName("Main Room");
        room.setCapacity(16);

        assertEquals("Main Room", room.getName());
        assertEquals(16, room.getCapacity());
    }

    @Test
    void userExposesCredentialsAndRole() {
        User user = new User("alice", "secret", "admin");

        assertEquals("alice", user.getUsername());
        assertEquals("secret", user.getPassword());
        assertEquals("admin", user.getRole());
    }
}
