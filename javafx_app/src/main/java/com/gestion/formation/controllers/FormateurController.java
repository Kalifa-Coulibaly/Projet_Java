package com.gestion.formation.controllers;

import com.gestion.formation.dao.FormateurDAO;
import com.gestion.formation.dao.UtilisateurDAO;
import com.gestion.formation.models.Formateur;
import com.gestion.formation.models.Utilisateur;
import com.gestion.formation.utils.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.shape.SVGPath;
import javafx.util.Callback;
import javafx.geometry.Pos;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class FormateurController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Formateur> tableView;
    @FXML private TableColumn<Formateur, String> colNom;
    @FXML private TableColumn<Formateur, String> colPrenom;
    @FXML private TableColumn<Formateur, String> colEmail;
    @FXML private TableColumn<Formateur, String> colSpecialite;
    @FXML private TableColumn<Formateur, String> colTelephone;
    @FXML private TableColumn<Formateur, Void> colActions;

    private FormateurDAO formateurDAO = new FormateurDAO();
    private ObservableList<Formateur> formateursList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        formateursList = FXCollections.observableArrayList(formateurDAO.getAll());
        tableView.setItems(formateursList);
        lblCount.setText(formateursList.size() + " formateur(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Formateur, Void>, TableCell<Formateur, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Formateur, Void> call(final TableColumn<Formateur, Void> param) {
                return new TableCell<>() {
                    private final Button btnEdit = new Button();
                    private final Button btnDelete = new Button();
                    private final Button btnAcces = new Button("🔑");
                    private final HBox pane = new HBox(8, btnEdit, btnDelete, btnAcces);

                    {
                        pane.setAlignment(Pos.CENTER_LEFT);
                        
                        // Edit Icon (Pencil)
                        SVGPath editIcon = new SVGPath();
                        editIcon.setContent("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z");
                        editIcon.setFill(javafx.scene.paint.Color.web("#94a3b8"));
                        btnEdit.setGraphic(editIcon);
                        btnEdit.getStyleClass().add("action-btn");
                        
                        // Delete Icon (Trash)
                        SVGPath deleteIcon = new SVGPath();
                        deleteIcon.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
                        deleteIcon.setFill(javafx.scene.paint.Color.web("#94a3b8"));
                        btnDelete.setGraphic(deleteIcon);
                        btnDelete.getStyleClass().add("action-btn");

                        btnEdit.setOnAction((ActionEvent event) -> {
                            Formateur data = getTableView().getItems().get(getIndex());
                            showDialog(data);
                        });

                        btnDelete.setOnAction((ActionEvent event) -> {
                            Formateur data = getTableView().getItems().get(getIndex());
                            handleSupprimer(data);
                        });

                        // Bouton créer accès
                        btnAcces.setStyle("-fx-background-color: #eff6ff; -fx-text-fill: #2563eb; -fx-background-radius: 6; -fx-font-size: 13px; -fx-cursor: hand; -fx-padding: 4 8;");
                        btnAcces.setTooltip(new Tooltip("Créer / Réiitialiser le compte de connexion"));
                        btnAcces.setOnAction((ActionEvent event) -> {
                            Formateur data = getTableView().getItems().get(getIndex());
                            showDialogCreerAcces(data);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(pane);
                        }
                    }
                };
            }
        };

        colActions.setCellFactory(cellFactory);
    }

    @FXML
    void handleAjouterModal(ActionEvent event) {
        showDialog(null);
    }

    private void showDialog(Formateur formateur) {
        boolean isNew = (formateur == null);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom");
        TextField txtPrenom = new TextField();
        txtPrenom.setPromptText("Prénom");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        TextField txtSpecialite = new TextField();
        txtSpecialite.setPromptText("Spécialité");
        TextField txtTelephone = new TextField();
        txtTelephone.setPromptText("Téléphone");

        if (!isNew) {
            txtNom.setText(formateur.getNom());
            txtPrenom.setText(formateur.getPrenom());
            txtEmail.setText(formateur.getEmail());
            txtSpecialite.setText(formateur.getSpecialite());
            txtTelephone.setText(formateur.getTelephone());
        }

        com.gestion.formation.utils.DialogUtils.styleInput(txtNom);
        com.gestion.formation.utils.DialogUtils.styleInput(txtPrenom);
        com.gestion.formation.utils.DialogUtils.styleInput(txtEmail);
        com.gestion.formation.utils.DialogUtils.styleInput(txtSpecialite);
        com.gestion.formation.utils.DialogUtils.styleInput(txtTelephone);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox row1 = new HBox(16,
            com.gestion.formation.utils.DialogUtils.formField("Nom *", txtNom),
            com.gestion.formation.utils.DialogUtils.formField("Prénom *", txtPrenom)
        );
        row1.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        HBox row2 = new HBox(16,
            com.gestion.formation.utils.DialogUtils.formField("Spécialité *", txtSpecialite),
            com.gestion.formation.utils.DialogUtils.formField("Téléphone", txtTelephone)
        );
        row2.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        form.getChildren().addAll(
            row1,
            row2,
            com.gestion.formation.utils.DialogUtils.formField("Email *", txtEmail)
        );

        Dialog<Formateur> dialog = com.gestion.formation.utils.DialogUtils.createStyledDialog(
            isNew ? "Nouveau Formateur" : "Modifier Formateur",
            isNew ? "Veuillez remplir les informations" : "Modification du formateur",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty() || txtSpecialite.getText().trim().isEmpty()) {
                    com.gestion.formation.utils.DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Les champs Nom, Prénom, Email et Spécialité sont obligatoires.");
                    return null;
                }
                return new Formateur(
                        formateur == null ? 0 : formateur.getId(),
                        txtNom.getText().trim(),
                        txtPrenom.getText().trim(),
                        txtEmail.getText().trim(),
                        txtSpecialite.getText().trim(),
                        txtTelephone.getText().trim()
                );
            }
            return null;
        });

        Optional<Formateur> result = dialog.showAndWait();
        result.ifPresent(resultFormateur -> {
            if (isNew) {
                formateurDAO.add(resultFormateur);
                com.gestion.formation.utils.DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Formateur ajouté avec succès !");
            } else {
                formateurDAO.update(resultFormateur);
                com.gestion.formation.utils.DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Formateur modifié avec succès !");
            }
            loadData();
        });
    }

    private void showDialogCreerAcces(Formateur formateur) {
        // Champ mot de passe
        PasswordField txtMdp = new PasswordField();
        txtMdp.setPromptText("Définir le mot de passe...");
        PasswordField txtConfirm = new PasswordField();
        txtConfirm.setPromptText("Confirmer le mot de passe...");

        DialogUtils.styleInput(txtMdp);
        DialogUtils.styleInput(txtConfirm);

        // Info sur le compte
        Label lblInfo = new Label("Email de connexion : " + formateur.getEmail());
        lblInfo.setStyle("-fx-font-size: 13px; -fx-text-fill: #2563eb; -fx-font-weight: bold; " +
                         "-fx-background-color: #eff6ff; -fx-padding: 10 14; -fx-background-radius: 8;");

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");
        form.getChildren().addAll(
            lblInfo,
            DialogUtils.formField("Mot de passe *", txtMdp),
            DialogUtils.formField("Confirmer le mot de passe *", txtConfirm)
        );

        Dialog<String> dialog = DialogUtils.createStyledDialog(
            "🔑 Créer l'accès Formateur",
            formateur.getPrenom() + " " + formateur.getNom() + " · rôle : Formateur",
            form
        );

        ButtonType saveBtn = new ButtonType("Créer l'accès", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                String mdp = txtMdp.getText();
                String confirm = txtConfirm.getText();
                if (mdp.isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "Le mot de passe est obligatoire.");
                    return null;
                }
                if (!mdp.equals(confirm)) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Les mots de passe ne correspondent pas !");
                    return null;
                }
                return mdp;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(mdp -> {
            UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
            Utilisateur user = new Utilisateur(
                0,
                formateur.getPrenom() + " " + formateur.getNom(),
                formateur.getEmail(),
                mdp,
                "Formateur"
            );
            boolean ok = utilisateurDAO.register(user);
            if (ok) {
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Accès créé !",
                    "✅ Le compte de connexion a été créé.\n\n" +
                    "Email    : " + formateur.getEmail() + "\n" +
                    "Rôle      : Formateur\n\n" +
                    "Le formateur peut maintenant se connecter !");
            } else {
                DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "❌ Impossible de créer le compte.\n" +
                    "Cet email est peut-être déjà utilisé.");
            }
        });
    }

    private void handleSupprimer(Formateur formateur) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer " + formateur.getNom() + " " + formateur.getPrenom() + " ?");
        String css = com.gestion.formation.utils.DialogUtils.class.getResource("/com/gestion/formation/css/modal.css") != null
            ? com.gestion.formation.utils.DialogUtils.class.getResource("/com/gestion/formation/css/modal.css").toExternalForm() : null;
        if (css != null) alert.getDialogPane().getStylesheets().add(css);
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            formateurDAO.delete(formateur.getId());
            loadData();
        }
    }
}
