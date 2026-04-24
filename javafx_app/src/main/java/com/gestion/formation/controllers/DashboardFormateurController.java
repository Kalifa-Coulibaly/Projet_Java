package com.gestion.formation.controllers;

import com.gestion.formation.Main;
import com.gestion.formation.utils.SessionUtilisateur;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Optional;

public class DashboardFormateurController {

    @FXML private VBox sidebarPane;
    @FXML private StackPane contentPane;
    @FXML private Label lblNomFormateur;
    @FXML private Label lblAvatarInitiale;

    private static final double SIDEBAR_WIDTH = 220;
    private boolean sidebarVisible = true;
    private Timeline currentAnimation;

    @FXML
    public void initialize() {
        sidebarPane.setPrefWidth(SIDEBAR_WIDTH);

        // Afficher le nom du formateur connecté
        var user = SessionUtilisateur.getInstance().getUtilisateur();
        if (user != null) {
            lblNomFormateur.setText(user.getNomComplet());
            String initiale = user.getNomComplet().isEmpty() ? "F" : String.valueOf(user.getNomComplet().charAt(0)).toUpperCase();
            lblAvatarInitiale.setText(initiale);
        }

        // Charger la home par défaut
        loadView("HomeFormateur");
    }

    @FXML
    void toggleMenu(ActionEvent event) {
        if (currentAnimation != null && currentAnimation.getStatus() == Animation.Status.RUNNING) {
            currentAnimation.stop();
        }
        double targetWidth = sidebarVisible ? 0 : SIDEBAR_WIDTH;
        currentAnimation = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(sidebarPane.prefWidthProperty(), sidebarPane.getPrefWidth()),
                new KeyValue(sidebarPane.minWidthProperty(), sidebarPane.getMinWidth()),
                new KeyValue(sidebarPane.maxWidthProperty(), sidebarPane.getMaxWidth())
            ),
            new KeyFrame(Duration.millis(220),
                new KeyValue(sidebarPane.prefWidthProperty(), targetWidth),
                new KeyValue(sidebarPane.minWidthProperty(), targetWidth),
                new KeyValue(sidebarPane.maxWidthProperty(), targetWidth)
            )
        );
        if (sidebarVisible) {
            sidebarPane.getChildrenUnmodifiable().forEach(node -> node.setOpacity(0));
        } else {
            currentAnimation.setOnFinished(e ->
                sidebarPane.getChildrenUnmodifiable().forEach(node -> node.setOpacity(1))
            );
        }
        currentAnimation.play();
        sidebarVisible = !sidebarVisible;
    }

    @FXML void showTableauDeBord(ActionEvent event) { loadView("HomeFormateur"); }
    @FXML void showSessions(ActionEvent event)      { loadView("Sessions"); }
    @FXML void showSeances(ActionEvent event)       { loadView("Seances"); }
    @FXML void showPresences(ActionEvent event)     { loadView("Presences"); }

    @FXML
    void handleLogout(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Vous êtes sur le point de vous déconnecter");
        alert.setContentText("Voulez-vous continuer ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            SessionUtilisateur.getInstance().clear();
            try {
                Main.navigateTo("views/Login", 960, 620, false);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadView(String viewName) {
        try {
            Parent view = FXMLLoader.load(Main.class.getResource("views/" + viewName + ".fxml"));
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue : " + viewName);
        }
    }
}
