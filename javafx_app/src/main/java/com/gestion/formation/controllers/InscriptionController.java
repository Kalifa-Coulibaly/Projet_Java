package com.gestion.formation.controllers;

import com.gestion.formation.Main;
import com.gestion.formation.dao.UtilisateurDAO;
import com.gestion.formation.models.Utilisateur;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.io.IOException;

public class InscriptionController {

    @FXML private TextField txtNomComplet;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmPassword;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @FXML
    void handleRegister(ActionEvent event) {
        String nom = txtNomComplet.getText();
        String email = txtEmail.getText();
        String password = txtPassword.getText();
        String confPassword = txtConfirmPassword.getText();

        if(nom.isEmpty() || email.isEmpty() || password.isEmpty() || confPassword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Erreur", "Tous les champs sont obligatoires.");
            return;
        }

        if(!password.equals(confPassword)) {
            showAlert(Alert.AlertType.WARNING, "Erreur", "Les mots de passe ne correspondent pas.");
            return;
        }

        Utilisateur u = new Utilisateur(0, nom, email, password, "admin");
        boolean success = utilisateurDAO.register(u);

        if(success) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Inscription réussie ! Vous pouvez vous connecter.");
            try {
                Main.setRoot("views/Login");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue, l'email existe peut-être déjà.");
        }
    }

    @FXML
    void handleGoToLogin(MouseEvent event) {
        try {
            Main.setRoot("views/Login");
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
