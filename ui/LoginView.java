package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.User;
import service.AuthService;

public class LoginView {

    private final AuthService authService = new AuthService();

    public void show(Stage stage) {

        Label title = new Label("Meeting Room Booking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");

        Label subtitle = new Label("Login to continue");
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefHeight(38);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(38);

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(220);
        loginButton.setPrefHeight(40);
        loginButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");

        Label message = new Label();

        VBox card = new VBox(12, title, subtitle, usernameField, passwordField, loginButton, message);
        card.setPadding(new Insets(25));
        card.setMaxWidth(320);
        card.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 18;
                -fx-border-radius: 18;
                -fx-border-color: #e5e7eb;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 20, 0, 0, 6);
                """);
        card.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #eff6ff, #f8fafc);");

        loginButton.setOnAction(e -> {
            User user = authService.login(usernameField.getText().trim(), passwordField.getText());

            if (user == null) {
                message.setText("Login ไม่สำเร็จ");
                message.setStyle("-fx-text-fill: #dc2626;");
                return;
            }

            message.setText("");
            new DashboardView(user).show(stage);
        });

        Scene scene = new Scene(root, 520, 420);
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
    }
}