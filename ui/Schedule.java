package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Schedule {

    private final StringProperty time;
    private final StringProperty status;
    private final StringProperty bookedBy;

    public Schedule(String time, String status, String bookedBy) {
        this.time = new SimpleStringProperty(time);
        this.status = new SimpleStringProperty(status);
        this.bookedBy = new SimpleStringProperty(bookedBy);
    }

    public String getTime() {
        return time.get();
    }

    public String getStatus() {
        return status.get();
    }

    public String getBookedBy() {
        return bookedBy.get();
    }

    public void setStatus(String status) {
        this.status.set(status);
    }

    public void setBookedBy(String bookedBy) {
        this.bookedBy.set(bookedBy);
    }

    public StringProperty timeProperty() {
        return time;
    }

    public StringProperty statusProperty() {
        return status;
    }

    public StringProperty bookedByProperty() {
        return bookedBy;
    }
}