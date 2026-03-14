package service;

import data.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Booking;
import ui.Schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BookingService {

    private static final List<String> TIME_SLOTS = List.of(
            "09:00 - 10:00",
            "10:00 - 11:00",
            "11:00 - 12:00",
            "13:00 - 14:00",
            "14:00 - 15:00",
            "15:00 - 16:00"
    );

    public ObservableList<Schedule> getSchedule(String roomName, LocalDate date) {
        ObservableList<Schedule> rows = FXCollections.observableArrayList();

        for (String time : TIME_SLOTS) {
            Booking booking = findBooking(roomName, date, time);

            if (booking == null) {
                rows.add(new Schedule(time, "Available", ""));
            } else {
                rows.add(new Schedule(time, "Booked", booking.getBookedBy()));
            }
        }

        return rows;
    }

    public boolean bookRoom(String roomName, LocalDate date, String time, String bookedBy) {
        if (findBooking(roomName, date, time) != null) {
            return false;
        }

        Database.bookings.add(new Booking(roomName, date, time, bookedBy));
        return true;
    }

    public boolean isBooked(String roomName, LocalDate date, String time) {
        return findBooking(roomName, date, time) != null;
    }

    public String getRoomSummary(String roomName, LocalDate date) {
        int booked = 0;

        for (String time : TIME_SLOTS) {
            if (isBooked(roomName, date, time)) {
                booked++;
            }
        }

        int free = TIME_SLOTS.size() - booked;
        return free + " ว่าง / " + booked + " ไม่ว่าง";
    }

    public List<String> getHistoryText() {
        List<Booking> sorted = new ArrayList<>(Database.bookings);
        sorted.sort(Comparator.comparing(Booking::getDate).thenComparing(Booking::getTime));

        List<String> lines = new ArrayList<>();
        for (Booking booking : sorted) {
            lines.add(booking.getHistoryText());
        }
        return lines;
    }

    private Booking findBooking(String roomName, LocalDate date, String time) {
        for (Booking booking : Database.bookings) {
            if (booking.getRoomName().equalsIgnoreCase(roomName) &&
                booking.getDate().equals(date) &&
                booking.getTime().equals(time)) {
                return booking;
            }
        }
        return null;
    }
}