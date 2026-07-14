package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Room;
import model.User;
import service.AuthService;
import service.BookingService;
import service.RoomService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DashboardView {

    private final User currentUser;
    private final RoomService roomService = new RoomService();
    private final BookingService bookingService = new BookingService();
    private final AuthService authService = new AuthService();

    private final BorderPane root = new BorderPane();
    private final VBox roomButtonBox = new VBox(10);
    private final VBox adminPanel = new VBox(10);
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final Label greetingLabel = new Label();
    private final Label roleBadge = new Label();
    private final RoomScheduleView scheduleView;

    private String selectedRoom = null;
    private final List<Button> roomButtons = new ArrayList<>();

    public DashboardView(User currentUser) {
        this.currentUser = currentUser;
        this.scheduleView = new RoomScheduleView(currentUser);
        buildUI();
    }

    public void show(Stage stage) {
        Scene scene = new Scene(root, 1200, 700);
        stage.setTitle("Meeting Room Booking System");
        stage.setScene(scene);
        stage.show();
    }

    private void buildUI() {
        root.setStyle("-fx-background-color: #f3f4f6;");

        buildTopBar();
        buildLeftPanel();
        buildCenterPanel();
        buildRightPanel();

        selectRoom(getFirstRoomName());
    }

    private void buildTopBar() {
        Label title = new Label("Meeting Room Booking System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        greetingLabel.setText("Hello, " + currentUser.getUsername());
        greetingLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        roleBadge.setText(currentUser.getRole().equals("admin") ? "ADMIN" : "USER");
        roleBadge.setStyle("""
                -fx-background-color: white;
                -fx-text-fill: #111827;
                -fx-padding: 6 12;
                -fx-background-radius: 999;
                -fx-font-weight: bold;
                """);

        datePicker.setValue(LocalDate.now());
        datePicker.setPrefWidth(160);

        datePicker.valueProperty().addListener((obs, oldV, newV) -> {
            scheduleView.setDate(newV);
            refreshRoomButtons();
        });

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> {
            // ไม่ close แอป แค่กลับไปหน้า login
            new LoginView().show((Stage) root.getScene().getWindow());
        });

        HBox left = new HBox(14, title);
        left.setAlignment(Pos.CENTER_LEFT);

        HBox right = new HBox(10, roleBadge, greetingLabel, datePicker, logoutBtn);
        right.setAlignment(Pos.CENTER_RIGHT);

        BorderPane top = new BorderPane();
        top.setLeft(left);
        top.setRight(right);
        top.setPadding(new Insets(16));
        top.setStyle("-fx-background-color: linear-gradient(to right, #1d4ed8, #2563eb);");

        root.setTop(top);
    }

    private void buildLeftPanel() {
        Label roomsTitle = new Label("Rooms");
        roomsTitle.setStyle(Styles.SECTION_TITLE);

        roomButtonBox.setPadding(new Insets(0, 0, 10, 0));

        ScrollPane scrollPane = new ScrollPane(roomButtonBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPrefViewportHeight(430);

        VBox leftPanel = new VBox(14, roomsTitle, scrollPane);
        leftPanel.setPadding(new Insets(18));
        leftPanel.setPrefWidth(290);
        leftPanel.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #e5e7eb;
                -fx-border-width: 0 1 0 0;
                """);

        root.setLeft(leftPanel);
        refreshRoomButtons();
    }

    private void buildCenterPanel() {
        scheduleView.setDate(datePicker.getValue());

        VBox centerWrap = new VBox(scheduleView.getView());
        centerWrap.setPadding(new Insets(18));
        root.setCenter(centerWrap);
    }

    private void buildRightPanel() {
        adminPanel.setPadding(new Insets(16));
        adminPanel.setPrefWidth(260);
        adminPanel.setStyle("""
                -fx-background-color: #f8fafc;
                -fx-border-color: #e5e7eb;
                -fx-border-width: 0 0 0 1;
                """);

        Label adminTitle = new Label("Admin Tools");
        adminTitle.setStyle(Styles.SECTION_TITLE);

        Label adminDesc = new Label("Visible only for admin");
        adminDesc.setStyle(Styles.MUTED_TEXT);

        Button addRoomBtn = createAdminButton("＋ Add Room", "Create new meeting room", this::addRoom);
        Button editRoomBtn = createAdminButton("✎ Edit Room", "Modify room name/capacity", this::editRoom);
        Button deleteRoomBtn = createAdminButton("✕ Delete Room", "Remove a room", this::deleteRoom);
        Button addUserBtn = createAdminButton("👤 Add User", "Create user / admin account", this::addUser);
        Button historyBtn = createAdminButton("📜 Booking History", "View all bookings", this::showHistory);

        adminPanel.getChildren().addAll(adminTitle, adminDesc, addRoomBtn, editRoomBtn, deleteRoomBtn, addUserBtn, historyBtn);

        if (currentUser.getRole().equals("admin")) {
            root.setRight(adminPanel);
        } else {
            root.setRight(null);
        }
    }

    private Button createAdminButton(String title, String subText, Runnable action) {
        Label main = new Label(title);
        main.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label sub = new Label(subText);
        sub.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");

        VBox text = new VBox(2, main, sub);

        Button btn = new Button();
        btn.setGraphic(text);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setWrapText(true);
        btn.setPrefWidth(220);
        btn.setPrefHeight(64);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #cbd5e1;
                -fx-border-radius: 12;
                -fx-background-radius: 12;
                -fx-padding: 10 14;
                """);

        btn.setOnAction(e -> action.run());
        return btn;
    }

    private void refreshRoomButtons() {
        roomButtonBox.getChildren().clear();
        roomButtons.clear();

        List<Room> rooms = roomService.getRooms();

        if (rooms.isEmpty()) {
            Label empty = new Label("No rooms available");
            empty.setStyle(Styles.MUTED_TEXT);
            roomButtonBox.getChildren().add(empty);
            return;
        }

        for (Room room : rooms) {
            Button btn = new Button();
            btn.setPrefHeight(68);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setWrapText(true);

            String summary = bookingService.getRoomSummary(room.getName(), datePicker.getValue());
            btn.setText(room.getName() + "\n" + summary);

            boolean selected = room.getName().equals(selectedRoom);
            btn.setStyle(selected
                    ? """
                      -fx-background-color: #2563eb;
                      -fx-text-fill: white;
                      -fx-font-weight: bold;
                      -fx-background-radius: 14;
                      -fx-border-radius: 14;
                      """
                    : """
                      -fx-background-color: #f9fafb;
                      -fx-text-fill: #111827;
                      -fx-border-color: #d1d5db;
                      -fx-border-radius: 14;
                      -fx-background-radius: 14;
                      """);

            btn.setOnAction(e -> selectRoom(room.getName()));

            roomButtons.add(btn);
            roomButtonBox.getChildren().add(btn);
        }
    }

    private void selectRoom(String roomName) {
        if (roomName == null) {
            selectedRoom = null;
            scheduleView.setRoom(null);
            return;
        }

        selectedRoom = roomName;
        scheduleView.setRoom(roomName);
        scheduleView.setDate(datePicker.getValue());
        refreshRoomButtons();
    }

    private String getFirstRoomName() {
        List<Room> rooms = roomService.getRooms();
        if (rooms.isEmpty()) {
            return null;
        }
        return rooms.get(0).getName();
    }

    private void addRoom() {
        var nameResult = Dialogs.promptNonBlank("Add Room", "Enter room name", "Room name:", null);
        if (nameResult.isEmpty()) return;
        String name = nameResult.get();

        var capResult = Dialogs.prompt("Add Room", "Enter room capacity", "Capacity:", "10");
        if (capResult.isEmpty()) return;

        Integer capacity = Dialogs.parseIntOrError(capResult.get(), "Capacity must be a number");
        if (capacity == null) return;

        boolean ok = roomService.addRoom(name, capacity);
        if (!ok) {
            Dialogs.error("Room already exists");
            return;
        }

        refreshRoomButtons();
        selectRoom(name);
    }

    private void editRoom() {
        List<String> names = roomService.getRoomNames();
        if (names.isEmpty()) {
            Dialogs.warning("No room to edit");
            return;
        }

        var chosen = Dialogs.choose("Edit Room", "Choose room to edit", "Room:",
                selectedRoom != null ? selectedRoom : names.get(0), names);
        if (chosen.isEmpty()) return;

        String oldName = chosen.get();

        var newNameResult = Dialogs.promptNonBlank("Edit Room", "New room name", "Room name:", oldName);
        if (newNameResult.isEmpty()) return;
        String newName = newNameResult.get();

        var capResult = Dialogs.prompt("Edit Room", "New room capacity", "Capacity:", "10");
        if (capResult.isEmpty()) return;

        Integer capacity = Dialogs.parseIntOrError(capResult.get(), "Capacity must be a number");
        if (capacity == null) return;

        boolean ok = roomService.updateRoom(oldName, newName, capacity);
        if (!ok) {
            Dialogs.error("Cannot update room");
            return;
        }

        if (oldName.equals(selectedRoom)) {
            selectedRoom = newName;
        }

        refreshRoomButtons();
        scheduleView.setRoom(selectedRoom);
    }

    private void deleteRoom() {
        List<String> names = roomService.getRoomNames();
        if (names.isEmpty()) {
            Dialogs.warning("No room to delete");
            return;
        }

        var chosen = Dialogs.choose("Delete Room", "Choose room to delete", "Room:",
                selectedRoom != null ? selectedRoom : names.get(0), names);
        if (chosen.isEmpty()) return;

        String room = chosen.get();

        Dialogs.confirm("Confirm Delete", "Delete " + room + " ?", () -> {
            roomService.deleteRoom(room);

            if (room.equals(selectedRoom)) {
                selectedRoom = getFirstRoomName();
                scheduleView.setRoom(selectedRoom);
            }

            refreshRoomButtons();
        });
    }

    private void addUser() {
        var userResult = Dialogs.promptNonBlank("Add User", "Enter username", "Username:", null);
        if (userResult.isEmpty()) return;

        var passResult = Dialogs.promptNonBlank("Add User", "Enter password", "Password:", null);
        if (passResult.isEmpty()) return;

        var roleResult = Dialogs.choose("Add User", "Choose role", "Role:", "user", List.of("user", "admin"));
        if (roleResult.isEmpty()) return;

        boolean ok = authService.addUser(userResult.get(), passResult.get(), roleResult.get());
        if (!ok) {
            Dialogs.error("Username already exists");
            return;
        }

        Dialogs.info("User added successfully");
    }

    private void showHistory() {
        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(bookingService.getHistoryText());

        VBox box = new VBox(10, new Label("Booking History"), listView);
        box.setPadding(new Insets(15));
        listView.setPrefHeight(350);

        Stage stage = new Stage();
        stage.setTitle("Booking History");
        stage.setScene(new Scene(box, 700, 450));
        stage.show();
    }
}