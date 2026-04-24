package com.gestion.formation.controllers;

import com.gestion.formation.dao.GroupeDAO;
import com.gestion.formation.dao.SessionDAO;
import com.gestion.formation.models.Groupe;
import com.gestion.formation.models.Session;
import com.gestion.formation.utils.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Callback;
import javafx.util.StringConverter;
import javafx.geometry.Insets;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class GroupesController implements Initializable {

    @FXML private TableView<Groupe> tableView;
    @FXML private Label lblCount;
    @FXML private TableColumn<Groupe, Void> colActions;

    private GroupeDAO groupeDAO = new GroupeDAO();
    private ObservableList<Groupe> groupesList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    @FXML
    void loadData() {
        groupesList = FXCollections.observableArrayList(groupeDAO.getAll());
        tableView.setItems(groupesList);
        lblCount.setText(groupesList.size() + " groupe(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Groupe, Void>, TableCell<Groupe, Void>> cf = param -> new TableCell<>() {
            private final Button btnEdit = new Button();
            private final Button btnDelete = new Button();
            private final HBox pane = new HBox(10, btnEdit, btnDelete);

            {
                pane.setAlignment(Pos.CENTER_LEFT);
                SVGPath editIcon = new SVGPath();
                editIcon.setContent("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z");
                editIcon.setFill(javafx.scene.paint.Color.web("#64748b"));
                btnEdit.setGraphic(editIcon); btnEdit.getStyleClass().add("action-btn");

                SVGPath deleteIcon = new SVGPath();
                deleteIcon.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
                deleteIcon.setFill(javafx.scene.paint.Color.web("#ef4444"));
                btnDelete.setGraphic(deleteIcon); btnDelete.getStyleClass().add("action-btn");

                btnEdit.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
                btnDelete.setOnAction(e -> handleSupprimer(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        };
        colActions.setCellFactory(cf);
    }

    @FXML
    void handleAjouterModal(ActionEvent event) {
        showDialog(null);
    }

    private void showDialog(Groupe groupe) {
        boolean isNew = (groupe == null);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom du Groupe (Ex: A, B, Matin)");
        
        ComboBox<Session> cbSession = new ComboBox<>();
        SessionDAO sessionDAO = new SessionDAO();
        cbSession.setItems(FXCollections.observableArrayList(sessionDAO.getAll()));
        cbSession.setPromptText("Sélectionner la session");
        cbSession.setConverter(new StringConverter<Session>() {
            @Override public String toString(Session s) { return s == null ? "" : "Session " + s.getId() + " - " + s.getNomFormation(); }
            @Override public Session fromString(String s) { return null; }
        });

        if (!isNew) {
            txtNom.setText(groupe.getNom());
            cbSession.getItems().stream().filter(s -> s.getId() == groupe.getSessionId()).findFirst().ifPresent(cbSession::setValue);
        }

        DialogUtils.styleInput(txtNom);
        DialogUtils.styleInput(cbSession);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        form.getChildren().addAll(
            DialogUtils.formField("Nom du Groupe *", txtNom),
            DialogUtils.formField("Session *", cbSession)
        );

        Dialog<Groupe> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouveau Groupe" : "Modifier Groupe",
            isNew ? "Veuillez saisir les informations du groupe." : "Modifier les informations.",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    String nom = txtNom.getText().trim();
                    if (nom.isEmpty() || cbSession.getValue() == null) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "Veuillez remplir tous les champs obligatoires.");
                        return null;
                    }
                    return new Groupe(isNew ? 0 : groupe.getId(), nom, cbSession.getValue().getId());
                } catch (Exception e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur s'est produite lors de la saisie.");
                    return null;
                }
            }
            return null;
        });

        Optional<Groupe> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                groupeDAO.add(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Groupe ajouté avec succès.");
            } else {
                groupeDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Groupe modifié avec succès.");
            }
            loadData();
        });
    }

    private void handleSupprimer(Groupe groupe) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Êtes-vous sûr de vouloir supprimer le groupe " + groupe.getNom() + " ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            groupeDAO.delete(groupe.getId());
            loadData();
        }
    }
}
