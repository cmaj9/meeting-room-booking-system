package ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.User;
import service.BookingService;

import java.time.LocalDate;

public class RoomScheduleView {

    private final VBox root = new VBox(12);
    private final Label titleLabel = new Label("Select a room");
    private final Label infoLabel = new Label("Please choose a room from the left side.");
    private final TableView<Schedule> table = new TableView<>();
    private final Button bookButton = new Button("Book Selected Time");

    private final BookingService bookingService = new BookingService();
    private final User currentUser;

    private String selectedRoom = null;
    private LocalDate selectedDate = LocalDate.now();

    public RoomScheduleView(User currentUser) {
        this.currentUser = currentUser;
        build();
    }

    private void build() {
        root.setPadding(new Insets(18));
        root.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 18;
                -fx-border-radius: 18;
                -fx-border-color: #e5e7eb;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 18, 0, 0, 4);
                """);

        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        infoLabel.setStyle("-fx-text-fill: #6b7280;");

        TableColumn<Schedule, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(c -> c.getValue().timeProperty());

        TableColumn<Schedule, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> c.getValue().statusProperty());
        statusCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);

                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-alignment: CENTER; "
                            + (status.equals("Booked")
                            ? "-fx-background-color: #ef4444;"
                            : "-fx-background-color: #22c55e;"));
                }
            }
        });

        TableColumn<Schedule, String> bookedByCol = new TableColumn<>("Booked By");
        bookedByCol.setCellValueFactory(c -> c.getValue().bookedByProperty());

        table.getColumns().setAll(timeCol, statusCol, bookedByCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(360);

        bookButton.setPrefHeight(40);
        bookButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        bookButton.setDisable(true);

        bookButton.setOnAction(e -> bookSelectedTime());

        root.getChildren().addAll(titleLabel, infoLabel, table, bookButton);
    }

    public void setRoom(String room) {
        this.selectedRoom = room;
        refresh();
    }

    public void setDate(LocalDate date) {
        this.selectedDate = date;
        refresh();
    }

    public VBox getView() {
        return root;
    }

    private void refresh() {
        if (selectedRoom == null) {
            titleLabel.setText("Select a room");
            infoLabel.setText("Please choose a room from the left side.");
            table.setItems(null);
            bookButton.setDisable(true);
            return;
        }

        titleLabel.setText(selectedRoom + " > " + selectedDate);
        infoLabel.setText("Click an available time then press Book Selected Time.");

        table.setItems(bookingService.getSchedule(selectedRoom, selectedDate));
        bookButton.setDisable(false);
    }

    private void bookSelectedTime() {
        Schedule selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "กรุณาเลือกช่วงเวลาก่อน").show();
            return;
        }

        if (selected.getStatus().equals("Booked")) {
            new Alert(Alert.AlertType.ERROR, "ช่วงเวลานี้ถูกจองแล้ว").show();
            return;
        }

        boolean ok = bookingService.bookRoom(selectedRoom, selectedDate, selected.getTime(), currentUser.getUsername());

        if (ok) {
            new Alert(Alert.AlertType.INFORMATION, "จองห้องสำเร็จ").show();
            refresh();
        } else {
            new Alert(Alert.AlertType.ERROR, "จองไม่สำเร็จ").show();
        }
    }
}