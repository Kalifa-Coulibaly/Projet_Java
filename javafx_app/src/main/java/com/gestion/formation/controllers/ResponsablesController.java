package com.gestion.formation.controllers;

import com.gestion.formation.dao.UtilisateurDAO;
import com.gestion.formation.models.Utilisateur;
import com.gestion.formation.utils.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.util.Callback;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class ResponsablesController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Utilisateur> tableView;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colEmail;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, Void> colActions;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private ObservableList<Utilisateur> userList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        userList = FXCollections.observableArrayList(utilisateurDAO.getAll());
        tableView.setItems(userList);
        lblCount.setText(userList.size() + " responsable(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Utilisateur, Void>, TableCell<Utilisateur, Void>> cellFactory = param -> new TableCell<>() {
            private final Button btnEdit = new Button();
            private final Button btnDelete = new Button();
            private final HBox pane = new HBox(10, btnEdit, btnDelete);

            {
                pane.setAlignment(Pos.CENTER_LEFT);
                SVGPath editIcon = new SVGPath();
                editIcon.setContent("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z");
                editIcon.setFill(javafx.scene.paint.Color.web("#64748b"));
                btnEdit.setGraphic(editIcon);
                btnEdit.getStyleClass().add("action-btn");

                SVGPath deleteIcon = new SVGPath();
                deleteIcon.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
                deleteIcon.setFill(javafx.scene.paint.Color.web("#ef4444"));
                btnDelete.setGraphic(deleteIcon);
                btnDelete.getStyleClass().add("action-btn");

                btnEdit.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
                btnDelete.setOnAction(e -> handleSupprimer(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        };
        colActions.setCellFactory(cellFactory);
    }

    @FXML
    void handleAjouterModal(ActionEvent event) {
        showDialog(null);
    }

    private void showDialog(Utilisateur user) {
        boolean isNew = (user == null);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom complet");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Mot de passe");
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("Admin", "Responsable", "Secretaire");
        cbRole.setValue("Responsable");

        if (!isNew) {
            txtNom.setText(user.getNomComplet());
            txtEmail.setText(user.getEmail());
            cbRole.setValue(user.getRole());
            txtPass.setDisable(true); // On ne change pas le mdp ici pour simplifier
            txtPass.setPromptText("(Mot de passe masqué)");
        }

        DialogUtils.styleInput(txtNom);
        DialogUtils.styleInput(txtEmail);
        DialogUtils.styleInput(txtPass);
        DialogUtils.styleInput(cbRole);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        form.getChildren().addAll(
            DialogUtils.formField("Nom Complet *", txtNom),
            DialogUtils.formField("Email *", txtEmail),
            DialogUtils.formField("Mot de passe *", txtPass),
            DialogUtils.formField("Rôle", cbRole)
        );

        Dialog<Utilisateur> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouveau Responsable" : "Modifier Responsable",
            isNew ? "Créer un compte accès pour le staff" : "Modifier les accès",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (txtNom.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty() || (isNew && txtPass.getText().isEmpty())) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "Veuillez remplir les informations obligatoires.");
                    return null;
                }
                return new Utilisateur(
                    isNew ? 0 : user.getId(),
                    txtNom.getText().trim(),
                    txtEmail.getText().trim(),
                    isNew ? txtPass.getText() : user.getMotDePasse(),
                    cbRole.getValue()
                );
            }
            return null;
        });

        Optional<Utilisateur> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                utilisateurDAO.register(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Compte responsable créé !");
            } else {
                utilisateurDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Compte mis à jour !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Utilisateur user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce responsable ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            utilisateurDAO.delete(user.getId());
            loadData();
        }
    }
}
