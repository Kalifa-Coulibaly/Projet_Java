package com.gestion.formation.controllers;

import com.gestion.formation.Main;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Optional;

public class DashboardController {

    @FXML private VBox sidebarPane;
    @FXML private StackPane contentPane;

    private static final double SIDEBAR_WIDTH = 250;
    private boolean sidebarVisible = true;
    private Timeline currentAnimation;

    @FXML
    public void initialize() {
        // Set initial sidebar width properly
        sidebarPane.setPrefWidth(SIDEBAR_WIDTH);
        loadView("Home");
    }

    @FXML
    void toggleMenu(ActionEvent event) {
        // Stop any running animation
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

        // Hide text elements when sidebar is closing
        if (sidebarVisible) {
            sidebarPane.getChildrenUnmodifiable().forEach(node -> {
                node.setOpacity(0);
            });
        } else {
            currentAnimation.setOnFinished(e -> {
                sidebarPane.getChildrenUnmodifiable().forEach(node -> {
                    node.setOpacity(1);
                });
            });
        }

        currentAnimation.play();
        sidebarVisible = !sidebarVisible;
    }

    @FXML void showTableauDeBord(ActionEvent event) { loadView("Home"); }
    @FXML void showApprenants(ActionEvent event)    { loadView("Apprenants"); }
    @FXML void showFormateurs(ActionEvent event)    { loadView("Formateurs"); }
    @FXML void showFormations(ActionEvent event)    { loadView("Formations"); }
    @FXML void showTypesFormations(ActionEvent event) { loadView("TypesFormations"); }
    @FXML void showInscriptions(ActionEvent event)  { loadView("Inscriptions"); }
    @FXML void showSalles(ActionEvent event)        { loadView("Salles"); }
    @FXML void showSessions(ActionEvent event)      { loadView("Sessions"); }
    @FXML void showGroupes(ActionEvent event)       { loadView("Groupes"); }
    @FXML void showSeances(ActionEvent event)       { loadView("Seances"); }
    @FXML void showPlanning(ActionEvent event)      { loadView("Planning"); }
    @FXML void showPaiements(ActionEvent event)     { loadView("Paiements"); }
    @FXML void showPresences(ActionEvent event)     { loadView("Presences"); }
    @FXML void showAttestations(ActionEvent event)  { loadView("Attestations"); }

    @FXML
    void handleLogout(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Vous êtes sur le point de vous déconnecter");
        alert.setContentText("Voulez-vous continuer ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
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
