package com.gestion.formation.controllers;

import com.gestion.formation.Main;
import com.gestion.formation.dao.UtilisateurDAO;
import com.gestion.formation.models.Utilisateur;
import com.gestion.formation.utils.SessionUtilisateur;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @FXML
    void handleLogin(ActionEvent event) {
        String email = txtEmail.getText();
        String password = txtPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez remplir tous les champs.");
            return;
        }

        Utilisateur user = utilisateurDAO.authenticate(email, password);
        if (user != null) {
            // Sauvegarder la session
            SessionUtilisateur.getInstance().setUtilisateur(user);
            try {
                // Rediriger selon le rôle
                String role = user.getRole() != null ? user.getRole().toLowerCase() : "";
                if (role.equals("formateur")) {
                    Main.navigateTo("views/DashboardFormateur", 1280, 800, true);
                } else {
                    // Admin, Responsable, Secretaire -> Dashboard complet
                    Main.navigateTo("views/Dashboard", 1280, 800, true);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Email ou mot de passe incorrect.");
        }
    }

    @FXML
    void handleGoToInscription(MouseEvent event) {
        try {
            Main.setRoot("views/Inscription");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
