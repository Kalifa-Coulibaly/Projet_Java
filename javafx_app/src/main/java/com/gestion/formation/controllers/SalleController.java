package com.gestion.formation.controllers;

import com.gestion.formation.dao.SalleDAO;
import com.gestion.formation.models.Salle;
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

public class SalleController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Salle> tableView;
    @FXML private TableColumn<Salle, Integer> colId;
    @FXML private TableColumn<Salle, String> colNom;
    @FXML private TableColumn<Salle, Integer> colCapacite;
    @FXML private TableColumn<Salle, Void> colActions;

    private SalleDAO salleDAO = new SalleDAO();
    private ObservableList<Salle> sallesList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        sallesList = FXCollections.observableArrayList(salleDAO.getAll());
        tableView.setItems(sallesList);
        lblCount.setText(sallesList.size() + " salle(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Salle, Void>, TableCell<Salle, Void>> cf = param -> new TableCell<>() {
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

    private void showDialog(Salle salle) {
        boolean isNew = (salle == null);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Ex: Salle A");
        TextField txtCapacite = new TextField();
        txtCapacite.setPromptText("Ex: 30");

        if (!isNew) {
            txtNom.setText(salle.getNom());
            txtCapacite.setText(String.valueOf(salle.getCapacite()));
        }

        DialogUtils.styleInput(txtNom);
        DialogUtils.styleInput(txtCapacite);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        form.getChildren().addAll(
            DialogUtils.formField("Nom de la salle *", txtNom),
            DialogUtils.formField("Capacité (nombre de places) *", txtCapacite)
        );

        Dialog<Salle> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouvelle Salle" : "Modifier Salle",
            isNew ? "Ajouter une nouvelle salle au centre" : "Modifier les informations de la salle",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (txtNom.getText().trim().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "Le nom de la salle est obligatoire.");
                    return null;
                }
                try {
                    int capacite = Integer.parseInt(txtCapacite.getText().trim());
                    if (capacite <= 0) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Valeur invalide", "La capacité doit être supérieure à 0.");
                        return null;
                    }
                    return new Salle(isNew ? 0 : salle.getId(), txtNom.getText().trim(), capacite);
                } catch (NumberFormatException e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Format invalide", "La capacité doit être un nombre entier.");
                    return null;
                }
            }
            return null;
        });

        Optional<Salle> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                salleDAO.add(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Salle ajoutée avec succès !");
            } else {
                salleDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Salle modifiée avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Salle salle) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer la salle \"" + salle.getNom() + "\" ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            salleDAO.delete(salle.getId());
            loadData();
        }
    }
}
