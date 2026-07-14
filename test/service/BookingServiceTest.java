package service;

import data.Database;
import javafx.collections.ObservableList;
import model.Booking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ui.Schedule;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 7, 14);

    private final BookingService bookingService = new BookingService();

    @BeforeEach
    void setUp() {
        Database.bookings.clear();
    }

    @Test
    void getScheduleReturnsAllAvailableTimeSlots() {
        ObservableList<Schedule> schedule = bookingService.getSchedule("Room A", DATE);

        assertEquals(6, schedule.size());
        assertEquals(
                List.of(
                        "09:00 - 10:00",
                        "10:00 - 11:00",
                        "11:00 - 12:00",
                        "13:00 - 14:00",
                        "14:00 - 15:00",
                        "15:00 - 16:00"
                ),
                schedule.stream().map(Schedule::getTime).toList()
        );
        assertTrue(schedule.stream().allMatch(row ->
                row.getStatus().equals("Available") && row.getBookedBy().isEmpty()));
    }

    @Test
    void getScheduleMarksMatchingBookingAsBooked() {
        Database.bookings.add(new Booking("room a", DATE, "10:00 - 11:00", "alice"));

        ObservableList<Schedule> schedule = bookingService.getSchedule("Room A", DATE);
        Schedule booked = schedule.get(1);

        assertEquals("Booked", booked.getStatus());
        assertEquals("alice", booked.getBookedBy());
    }

    @Test
    void bookRoomAddsBookingAndRejectsDuplicateSlot() {
        assertTrue(bookingService.bookRoom("Room A", DATE, "09:00 - 10:00", "alice"));
        assertFalse(bookingService.bookRoom("room a", DATE, "09:00 - 10:00", "bob"));

        assertEquals(1, Database.bookings.size());
        Booking booking = Database.bookings.get(0);
        assertEquals("Room A", booking.getRoomName());
        assertEquals(DATE, booking.getDate());
        assertEquals("09:00 - 10:00", booking.getTime());
        assertEquals("alice", booking.getBookedBy());
    }

    @Test
    void bookingStateAndRoomSummaryReflectReservedSlots() {
        Database.bookings.add(new Booking("Room A", DATE, "09:00 - 10:00", "alice"));
        Database.bookings.add(new Booking("Room A", DATE, "13:00 - 14:00", "bob"));

        assertTrue(bookingService.isBooked("room a", DATE, "09:00 - 10:00"));
        assertFalse(bookingService.isBooked("Room A", DATE, "10:00 - 11:00"));
        assertFalse(bookingService.isBooked("Room A", DATE.plusDays(1), "09:00 - 10:00"));
        assertEquals("4 ว่าง / 2 ไม่ว่าง", bookingService.getRoomSummary("Room A", DATE));
    }

    @Test
    void getHistoryTextSortsByDateThenTime() {
        Database.bookings.add(new Booking(
                "Room B", DATE.plusDays(1), "09:00 - 10:00", "charlie"));
        Database.bookings.add(new Booking(
                "Room A", DATE, "13:00 - 14:00", "bob"));
        Database.bookings.add(new Booking(
                "Room A", DATE, "09:00 - 10:00", "alice"));

        assertEquals(
                List.of(
                        "alice | Room A | 14/07/2026 | 09:00 - 10:00",
                        "bob | Room A | 14/07/2026 | 13:00 - 14:00",
                        "charlie | Room B | 15/07/2026 | 09:00 - 10:00"
                ),
                bookingService.getHistoryText()
        );
    }
}
