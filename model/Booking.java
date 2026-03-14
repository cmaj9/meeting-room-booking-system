package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Booking {

    private String roomName;
    private LocalDate date;
    private String time;
    private String bookedBy;

    public Booking(String roomName, LocalDate date, String time, String bookedBy) {
        this.roomName = roomName;
        this.date = date;
        this.time = time;
        this.bookedBy = bookedBy;
    }

    public String getRoomName() {
        return roomName;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getHistoryText() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return bookedBy + " | " + roomName + " | " + date.format(fmt) + " | " + time;
    }
}