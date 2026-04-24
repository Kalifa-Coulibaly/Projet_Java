package com.gestion.formation.utils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Objects;

/**
 * Utilitaire pour créer des dialogues stylisés premium.
 */
public class DialogUtils {

    private static String getModalCss() {
        try {
            return Objects.requireNonNull(
                DialogUtils.class.getResource("/com/gestion/formation/css/modal.css")
            ).toExternalForm();
        } catch (Exception e) {
            return null;
        }
    }

    public static VBox createModalHeader(String title, String subtitle) {
        VBox header = new VBox(4);
        header.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563eb, #3b82f6);" +
            "-fx-padding: 22 28 22 28;" +
            "-fx-background-radius: 0;"
        );

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: white;");
        header.getChildren().add(lblTitle);

        if (subtitle != null && !subtitle.isEmpty()) {
            Label lblSub = new Label(subtitle);
            lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.75);");
            header.getChildren().add(lblSub);
        }
        return header;
    }

    public static VBox formField(String labelText, Control input) {
        VBox box = new VBox(6);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        styleInput(input);
        box.getChildren().addAll(lbl, input);
        return box;
    }

    /**
     * Applique le style premium aux champs de saisie.
     * Variables finales pour compatibilité avec les lambdas.
     */
    public static void styleInput(Control input) {
        final String normalStyle =
            "-fx-background-color: #f8fafc;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 14;" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #1e293b;" +
            "-fx-prompt-text-fill: #94a3b8;";

        final String focusedStyle =
            "-fx-background-color: white;" +
            "-fx-border-color: #3b82f6;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 14;" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #1e293b;" +
            "-fx-prompt-text-fill: #94a3b8;";

        if (input instanceof TextField tf) {
            tf.setStyle(normalStyle);
            tf.focusedProperty().addListener((obs, old, focused) ->
                tf.setStyle(Boolean.TRUE.equals(focused) ? focusedStyle : normalStyle)
            );
        } else if (input instanceof TextArea ta) {
            ta.setStyle(normalStyle);
            ta.focusedProperty().addListener((obs, old, focused) ->
                ta.setStyle(Boolean.TRUE.equals(focused) ? focusedStyle : normalStyle)
            );
        } else if (input instanceof ComboBox<?> cb) {
            cb.setStyle(
                "-fx-background-color: #f8fafc;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 3 8;" +
                "-fx-font-size: 14px;"
            );
            cb.setPrefWidth(250);
            cb.setMaxWidth(Double.MAX_VALUE);
        } else {
            input.setStyle(normalStyle);
        }
    }

    public static <T> Dialog<T> createStyledDialog(String title, String subtitle, VBox formContent) {
        Dialog<T> dialog = new Dialog<>();
        dialog.setTitle(null);
        dialog.setHeaderText(null);

        DialogPane pane = dialog.getDialogPane();

        String css = getModalCss();
        if (css != null) pane.getStylesheets().add(css);

        VBox container = new VBox();
        container.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        VBox header = createModalHeader(title, subtitle);
        container.getChildren().addAll(header, formContent);

        pane.setContent(container);
        pane.setStyle("-fx-background-color: white; -fx-padding: 0; -fx-background-radius: 12;");
        pane.setPrefWidth(500);

        return dialog;
    }

    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        String css = getModalCss();
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css);
        }
        alert.showAndWait();
    }
}
