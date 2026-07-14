package ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduleTest {

    @Test
    void exposesAndUpdatesScheduleValues() {
        Schedule schedule = new Schedule("09:00 - 10:00", "Available", "");

        schedule.setStatus("Booked");
        schedule.setBookedBy("alice");

        assertEquals("09:00 - 10:00", schedule.getTime());
        assertEquals("Booked", schedule.getStatus());
        assertEquals("alice", schedule.getBookedBy());
        assertEquals("09:00 - 10:00", schedule.timeProperty().get());
        assertEquals("Booked", schedule.statusProperty().get());
        assertEquals("alice", schedule.bookedByProperty().get());
    }
}
