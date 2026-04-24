package com.gestion.formation.controllers;

import com.gestion.formation.dao.InscriptionDAO;
import com.gestion.formation.models.Inscription;
import com.gestion.formation.dao.GroupeDAO;
import com.gestion.formation.models.Groupe;
import com.gestion.formation.dao.ApprenantDAO;
import com.gestion.formation.models.Apprenant;
import com.gestion.formation.dao.SessionDAO;
import com.gestion.formation.models.Session;
import com.gestion.formation.utils.DialogUtils;
import javafx.util.StringConverter;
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

public class InscriptionsController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Inscription> tableView;
    @FXML private TableColumn<Inscription, String> colApprenant;
    @FXML private TableColumn<Inscription, String> colFormation;
    @FXML private TableColumn<Inscription, String> colDate;
    @FXML private TableColumn<Inscription, String> colStatut;
    @FXML private TableColumn<Inscription, Void> colActions;

    private InscriptionDAO inscriptionDAO = new InscriptionDAO();
    private ObservableList<Inscription> inscriptionsList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupStatutColumn();
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        inscriptionsList = FXCollections.observableArrayList(inscriptionDAO.getAll());
        tableView.setItems(inscriptionsList);
        lblCount.setText(inscriptionsList.size() + " inscription(s)");
    }

    private void setupStatutColumn() {
        colStatut.setCellFactory(col -> new TableCell<>() {
            private final Label lbl = new Label();
            private final HBox pane = new HBox(lbl);
            { pane.setAlignment(Pos.CENTER_LEFT); }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                lbl.setText(item);
                String s = item.toLowerCase();
                if (s.contains("confirm")) {
                    lbl.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                } else if (s.contains("attente")) {
                    lbl.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                } else {
                    lbl.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
                setGraphic(pane);
            }
        });
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Inscription, Void>, TableCell<Inscription, Void>> cf = param -> new TableCell<>() {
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

    private void showDialog(Inscription inscription) {
        boolean isNew = (inscription == null);

        ComboBox<Apprenant> cbApprenant = new ComboBox<>();
        cbApprenant.setPromptText("Sélectionner Apprenant");
        ApprenantDAO apprenantDAO = new ApprenantDAO();
        cbApprenant.setItems(FXCollections.observableArrayList(apprenantDAO.getAll()));
        cbApprenant.setConverter(new StringConverter<Apprenant>() {
            @Override
            public String toString(Apprenant a) {
                return a == null ? "" : a.getNom() + " " + a.getPrenom() + " (ID: " + a.getId() + ")";
            }
            @Override
            public Apprenant fromString(String string) { return null; }
        });

        ComboBox<Session> cbSession = new ComboBox<>();
        cbSession.setPromptText("Sélectionner Session");
        SessionDAO sessionDAO = new SessionDAO();
        cbSession.setItems(FXCollections.observableArrayList(sessionDAO.getAll()));
        cbSession.setConverter(new StringConverter<Session>() {
            @Override
            public String toString(Session s) {
                return s == null ? "" : "Session " + s.getId() + " - " + s.getNomFormation();
            }
            @Override
            public Session fromString(String string) { return null; }
        });

        ComboBox<Groupe> cbGroupe = new ComboBox<>();
        cbGroupe.setPromptText("Sélectionner Groupe (Optionnel)");
        GroupeDAO groupeDAO = new GroupeDAO();
        cbGroupe.setConverter(new StringConverter<Groupe>() {
            @Override public String toString(Groupe g) { return g == null ? "" : g.getNom(); }
            @Override public Groupe fromString(String s) { return null; }
        });

        cbSession.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cbGroupe.setItems(FXCollections.observableArrayList(groupeDAO.getAllBySession(newVal.getId())));
            } else {
                cbGroupe.getItems().clear();
            }
        });

        TextField txtDate = new TextField();
        txtDate.setPromptText("AAAA-MM-JJ");
        ComboBox<String> cbStatut = new ComboBox<>();
        cbStatut.getItems().addAll("Confirmée", "En attente", "Annulée");

        if (!isNew) {
            cbApprenant.getItems().stream().filter(a -> a.getId() == inscription.getApprenantId()).findFirst().ifPresent(cbApprenant::setValue);
            cbSession.getItems().stream().filter(s -> s.getId() == inscription.getSessionId()).findFirst().ifPresent(s -> {
                cbSession.setValue(s);
                cbGroupe.setItems(FXCollections.observableArrayList(groupeDAO.getAllBySession(s.getId())));
                if (inscription.getGroupeId() > 0) {
                    cbGroupe.getItems().stream().filter(g -> g.getId() == inscription.getGroupeId()).findFirst().ifPresent(cbGroupe::setValue);
                }
            });
            txtDate.setText(inscription.getDateInscription());
            cbStatut.setValue(inscription.getStatut());
        } else {
            cbStatut.setValue("En attente");
        }

        DialogUtils.styleInput(cbApprenant);
        DialogUtils.styleInput(cbSession);
        DialogUtils.styleInput(cbGroupe);
        DialogUtils.styleInput(txtDate);
        DialogUtils.styleInput(cbStatut);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox row1 = new HBox(16,
            DialogUtils.formField("Apprenant *", cbApprenant),
            DialogUtils.formField("Session *", cbSession),
            DialogUtils.formField("Groupe", cbGroupe)
        );
        row1.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        form.getChildren().addAll(
            row1,
            DialogUtils.formField("Date inscription (AAAA-MM-JJ) *", txtDate),
            DialogUtils.formField("Statut", cbStatut)
        );

        Dialog<Inscription> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouvelle Inscription" : "Modifier Inscription",
            isNew ? "Enregistrer une nouvelle inscription" : "Modifier les informations",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    if (cbApprenant.getValue() == null || cbSession.getValue() == null) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "L'apprenant et la session sont obligatoires.");
                        return null;
                    }
                    int aId = cbApprenant.getValue().getId();
                    int sId = cbSession.getValue().getId();
                    int gId = cbGroupe.getValue() != null ? cbGroupe.getValue().getId() : 0;
                    if (txtDate.getText().trim().isEmpty()) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "La date est obligatoire.");
                        return null;
                    }
                    return new Inscription(
                        isNew ? 0 : inscription.getId(),
                        aId, sId, gId, txtDate.getText().trim(),
                        cbStatut.getValue() != null ? cbStatut.getValue() : "En attente"
                    );
                } catch (Exception e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue.");
                    return null;
                }
            }
            return null;
        });

        Optional<Inscription> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                inscriptionDAO.add(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Inscription ajoutée avec succès !");
            } else {
                inscriptionDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Inscription modifiée avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Inscription inscription) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cette inscription ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            inscriptionDAO.delete(inscription.getId());
            loadData();
        }
    }
}
