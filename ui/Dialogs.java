package ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Optional;

public final class Dialogs {

    private Dialogs() {
    }

    public static void error(String message) {
        new Alert(Alert.AlertType.ERROR, message).show();
    }

    public static void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).show();
    }

    public static void warning(String message) {
        new Alert(Alert.AlertType.WARNING, message).show();
    }

    public static void confirm(String title, String message, Runnable onConfirm) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, message);
        confirm.setTitle(title);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                onConfirm.run();
            }
        });
    }

    public static Optional<String> prompt(String title, String header, String content, String defaultValue) {
        TextInputDialog dialog = defaultValue == null
                ? new TextInputDialog()
                : new TextInputDialog(defaultValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(content);
        return dialog.showAndWait();
    }

    public static Optional<String> promptNonBlank(String title, String header, String content, String defaultValue) {
        return prompt(title, header, content, defaultValue)
                .map(String::trim)
                .filter(value -> !value.isEmpty());
    }

    public static Optional<String> choose(String title, String header, String content,
                                          String defaultValue, List<String> options) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(defaultValue, options);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(content);
        return dialog.showAndWait();
    }

    public static Integer parseIntOrError(String text, String errorMessage) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            error(errorMessage);
            return null;
        }
    }
}
