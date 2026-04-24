package com.gestion.formation.controllers;

import com.gestion.formation.dao.ApprenantDAO;
import com.gestion.formation.models.Apprenant;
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

public class ApprenantController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Apprenant> tableView;
    @FXML private TableColumn<Apprenant, String> colCin;
    @FXML private TableColumn<Apprenant, String> colNom;
    @FXML private TableColumn<Apprenant, String> colPrenom;
    @FXML private TableColumn<Apprenant, String> colEmail;
    @FXML private TableColumn<Apprenant, String> colTelephone;
    @FXML private TableColumn<Apprenant, Void> colActions;

    private ApprenantDAO apprenantDAO = new ApprenantDAO();
    private ObservableList<Apprenant> apprenantsList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        apprenantsList = FXCollections.observableArrayList(apprenantDAO.getAll());
        tableView.setItems(apprenantsList);
        lblCount.setText(apprenantsList.size() + " apprenant(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Apprenant, Void>, TableCell<Apprenant, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Apprenant, Void> call(final TableColumn<Apprenant, Void> param) {
                return new TableCell<>() {
                    private final Button btnEdit = new Button();
                    private final Button btnDelete = new Button();
                    private final HBox pane = new HBox(10, btnEdit, btnDelete);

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
                            Apprenant data = getTableView().getItems().get(getIndex());
                            showDialog(data);
                        });

                        btnDelete.setOnAction((ActionEvent event) -> {
                            Apprenant data = getTableView().getItems().get(getIndex());
                            handleSupprimer(data);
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

    private void showDialog(Apprenant apprenant) {
        boolean isNew = (apprenant == null);

        TextField txtCin = new TextField();
        txtCin.setPromptText("Ex: AB123456");
        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom");
        TextField txtPrenom = new TextField();
        txtPrenom.setPromptText("Prénom");
        DatePicker dpDateNaissance = new DatePicker();
        dpDateNaissance.setPromptText("Date de naissance");
        dpDateNaissance.setPrefWidth(Double.MAX_VALUE);
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        TextField txtTelephone = new TextField();
        txtTelephone.setPromptText("Téléphone");
        TextArea txtAdresse = new TextArea();
        txtAdresse.setPromptText("Adresse");
        txtAdresse.setPrefRowCount(3);

        if (!isNew) {
            txtCin.setText(apprenant.getCin());
            txtNom.setText(apprenant.getNom());
            txtPrenom.setText(apprenant.getPrenom());
            dpDateNaissance.setValue(apprenant.getDateNaissance());
            txtEmail.setText(apprenant.getEmail());
            txtTelephone.setText(apprenant.getTelephone());
            txtAdresse.setText(apprenant.getAdresse());
        }

        com.gestion.formation.utils.DialogUtils.styleInput(txtCin);
        com.gestion.formation.utils.DialogUtils.styleInput(txtNom);
        com.gestion.formation.utils.DialogUtils.styleInput(txtPrenom);
        dpDateNaissance.setStyle("-fx-font-size: 14px; -fx-background-color: white;"); 
        com.gestion.formation.utils.DialogUtils.styleInput(txtEmail);
        com.gestion.formation.utils.DialogUtils.styleInput(txtTelephone);
        com.gestion.formation.utils.DialogUtils.styleInput(txtAdresse);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox row1 = new HBox(16,
            com.gestion.formation.utils.DialogUtils.formField("Nom *", txtNom),
            com.gestion.formation.utils.DialogUtils.formField("Prénom *", txtPrenom)
        );
        row1.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        HBox row2 = new HBox(16,
            com.gestion.formation.utils.DialogUtils.formField("CIN *", txtCin),
            com.gestion.formation.utils.DialogUtils.formField("Date de Naissance", dpDateNaissance)
        );
        row2.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        
        HBox row3 = new HBox(16,
            com.gestion.formation.utils.DialogUtils.formField("Email", txtEmail),
            com.gestion.formation.utils.DialogUtils.formField("Téléphone", txtTelephone)
        );
        row3.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        form.getChildren().addAll(
            row1, row2, row3,
            com.gestion.formation.utils.DialogUtils.formField("Adresse", txtAdresse)
        );

        Dialog<Apprenant> dialog = com.gestion.formation.utils.DialogUtils.createStyledDialog(
            isNew ? "Nouvel Apprenant" : "Modifier Apprenant",
            isNew ? "Veuillez remplir les informations" : "Modification de l'apprenant",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (txtCin.getText().trim().isEmpty() || txtNom.getText().trim().isEmpty() || txtPrenom.getText().trim().isEmpty()) {
                    com.gestion.formation.utils.DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Les champs CIN, Nom et Prénom sont obligatoires.");
                    return null;
                }
                return new Apprenant(
                        apprenant == null ? 0 : apprenant.getId(),
                        txtCin.getText(),
                        txtNom.getText(),
                        txtPrenom.getText(),
                        dpDateNaissance.getValue(),
                        txtEmail.getText(),
                        txtTelephone.getText(),
                        txtAdresse.getText()
                );
            }
            return null;
        });

        Optional<Apprenant> result = dialog.showAndWait();
        result.ifPresent(resultApprenant -> {
            if (apprenant == null) {
                apprenantDAO.add(resultApprenant);
                com.gestion.formation.utils.DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Apprenant ajouté avec succès !");
            } else {
                apprenantDAO.update(resultApprenant);
                com.gestion.formation.utils.DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Apprenant modifié avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Apprenant apprenant) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer " + apprenant.getNom() + " " + apprenant.getPrenom() + " ?");
        String css = com.gestion.formation.utils.DialogUtils.class.getResource("/com/gestion/formation/css/modal.css") != null
            ? com.gestion.formation.utils.DialogUtils.class.getResource("/com/gestion/formation/css/modal.css").toExternalForm() : null;
        if (css != null) alert.getDialogPane().getStylesheets().add(css);
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            apprenantDAO.delete(apprenant.getId());
            loadData();
        }
    }
}
