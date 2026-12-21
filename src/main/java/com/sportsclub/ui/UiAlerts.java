package com.sportsclub.ui;

import com.sportsclub.exception.InvalidInputException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * Reusable styled alert dialogs and strict numeric parsing helpers for JavaFX views.
 */
public final class UiAlerts {

    private UiAlerts() {
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showDetailsDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);

        TextArea area = new TextArea(content);
        area.setEditable(false);
        area.setWrapText(false);
        area.getStyleClass().add("mono-area");
        area.setPrefSize(660, 400);

        VBox box = new VBox(area);
        VBox.setVgrow(area, Priority.ALWAYS);
        alert.getDialogPane().setContent(box);
        alert.setResizable(true);
        alert.showAndWait();
    }

    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static double parseDouble(String text, String fieldName) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "cannot be empty.");
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidInputException(fieldName, "must be a valid finite number.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new InvalidInputException(fieldName, "must be a valid decimal number.");
        }
    }

    public static int parseInt(String text, String fieldName) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "cannot be empty.");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidInputException(fieldName, "must be a valid whole number.");
        }
    }
}
