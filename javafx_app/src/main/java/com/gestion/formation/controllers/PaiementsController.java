package com.gestion.formation.controllers;

import com.gestion.formation.dao.PaiementDAO;
import com.gestion.formation.models.Paiement;
import com.gestion.formation.dao.InscriptionDAO;
import com.gestion.formation.models.Inscription;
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

public class PaiementsController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Paiement> tableView;
    @FXML private TableColumn<Paiement, String> colApprenant;
    @FXML private TableColumn<Paiement, String> colFormation;
    @FXML private TableColumn<Paiement, Double>  colMontant;
    @FXML private TableColumn<Paiement, String> colMethode;
    @FXML private TableColumn<Paiement, Void>   colActions;

    private PaiementDAO paiementDAO = new PaiementDAO();
    private ObservableList<Paiement> paiementsList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupMethodeColumn();
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        paiementsList = FXCollections.observableArrayList(paiementDAO.getAll());
        tableView.setItems(paiementsList);
        lblCount.setText(paiementsList.size() + " paiement(s)");
    }

    private void setupMethodeColumn() {
        colMethode.setCellFactory(col -> new TableCell<>() {
            private final Label lbl = new Label();
            private final HBox pane = new HBox(lbl);
            { pane.setAlignment(Pos.CENTER_LEFT); }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                lbl.setText(item);
                String s = item.toLowerCase();
                if (s.contains("carte")) {
                    lbl.setStyle("-fx-background-color: #ede9fe; -fx-text-fill: #6d28d9; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                } else if (s.contains("virement")) {
                    lbl.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                } else {
                    lbl.setStyle("-fx-background-color: #fff7ed; -fx-text-fill: #92400e; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
                setGraphic(pane);
            }
        });
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Paiement, Void>, TableCell<Paiement, Void>> cf = param -> new TableCell<>() {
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

    private void showDialog(Paiement paiement) {
        boolean isNew = (paiement == null);

        ComboBox<Inscription> cbInscription = new ComboBox<>();
        cbInscription.setPromptText("Sélectionner Inscription");
        InscriptionDAO inscriptionDAO = new InscriptionDAO();
        cbInscription.setItems(FXCollections.observableArrayList(inscriptionDAO.getAll()));
        cbInscription.setConverter(new StringConverter<Inscription>() {
            @Override
            public String toString(Inscription i) { return i == null ? "" : "N°" + i.getId() + " - " + i.getNomApprenant(); }
            @Override
            public Inscription fromString(String s) { return null; }
        });

        TextField txtMontant = new TextField();
        txtMontant.setPromptText("Ex: 3500.00");
        TextField txtDate = new TextField();
        txtDate.setPromptText("AAAA-MM-JJ");
        ComboBox<String> cbMethode = new ComboBox<>();
        cbMethode.getItems().addAll("Carte Bancaire", "Espèces", "Virement");

        if (!isNew) {
            cbInscription.getItems().stream().filter(i -> i.getId() == paiement.getInscriptionId()).findFirst().ifPresent(cbInscription::setValue);
            txtMontant.setText(String.valueOf(paiement.getMontant()));
            txtDate.setText(paiement.getDatePaiement());
            cbMethode.setValue(paiement.getMethode());
        } else {
            cbMethode.setValue("Carte Bancaire");
        }

        DialogUtils.styleInput(cbInscription);
        DialogUtils.styleInput(txtMontant);
        DialogUtils.styleInput(txtDate);
        DialogUtils.styleInput(cbMethode);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox row1 = new HBox(16,
            DialogUtils.formField("Inscription *", cbInscription),
            DialogUtils.formField("Montant (€) *", txtMontant)
        );
        row1.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        form.getChildren().addAll(
            row1,
            DialogUtils.formField("Date de paiement (AAAA-MM-JJ) *", txtDate),
            DialogUtils.formField("Méthode de paiement", cbMethode)
        );

        Dialog<Paiement> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouveau Paiement" : "Modifier Paiement",
            isNew ? "Enregistrer un nouveau paiement" : "Modifier les informations du paiement",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    if (cbInscription.getValue() == null) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "Veuillez sélectionner une inscription.");
                        return null;
                    }
                    int iId = cbInscription.getValue().getId();
                    double montant = Double.parseDouble(txtMontant.getText().trim().replace(",", "."));
                    if (txtDate.getText().trim().isEmpty()) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "La date est obligatoire.");
                        return null;
                    }
                    return new Paiement(
                        isNew ? 0 : paiement.getId(),
                        iId, montant,
                        txtDate.getText().trim(),
                        cbMethode.getValue() != null ? cbMethode.getValue() : "Carte Bancaire"
                    );
                } catch (NumberFormatException e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Format invalide", "Le montant doit être un chiffre.");
                    return null;
                }
            }
            return null;
        });

        Optional<Paiement> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                paiementDAO.add(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Paiement enregistré avec succès !");
            } else {
                paiementDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Paiement modifié avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Paiement p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce paiement ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            paiementDAO.delete(p.getId());
            loadData();
        }
    }
}
