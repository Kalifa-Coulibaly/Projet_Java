package com.gestion.formation.controllers;

import com.gestion.formation.dao.TypeFormationDAO;
import com.gestion.formation.models.TypeFormation;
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

public class TypesFormationsController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<TypeFormation> tableView;
    @FXML private TableColumn<TypeFormation, String> colNom;
    @FXML private TableColumn<TypeFormation, String> colDescription;
    @FXML private TableColumn<TypeFormation, Void> colActions;

    private TypeFormationDAO typeFormationDAO = new TypeFormationDAO();
    private ObservableList<TypeFormation> typeFormationList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        typeFormationList = FXCollections.observableArrayList(typeFormationDAO.getAll());
        tableView.setItems(typeFormationList);
        lblCount.setText(typeFormationList.size() + " type(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<TypeFormation, Void>, TableCell<TypeFormation, Void>> cellFactory = param -> new TableCell<>() {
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

    private void showDialog(TypeFormation type) {
        boolean isNew = (type == null);
        
        TextField txtNom = new TextField();
        txtNom.setPromptText("Ex: Informatique, Management...");
        TextArea txtDescription = new TextArea();
        txtDescription.setPromptText("Description optionnelle...");
        txtDescription.setPrefRowCount(3);

        if (!isNew) {
            txtNom.setText(type.getNom());
            txtDescription.setText(type.getDescription());
        }

        DialogUtils.styleInput(txtNom);
        DialogUtils.styleInput(txtDescription);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        form.getChildren().addAll(
            DialogUtils.formField("Nom du type *", txtNom),
            DialogUtils.formField("Description", txtDescription)
        );

        Dialog<TypeFormation> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouveau Type de Formation" : "Modifier Type",
            isNew ? "Ajouter une catégorie de formation" : "Modifier les informations",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (txtNom.getText().trim().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "Le nom est obligatoire.");
                    return null;
                }
                return new TypeFormation(isNew ? 0 : type.getId(), txtNom.getText().trim(), txtDescription.getText().trim());
            }
            return null;
        });

        Optional<TypeFormation> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                typeFormationDAO.add(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Type ajouté avec succès !");
            } else {
                typeFormationDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Type modifié avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(TypeFormation type) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce type ? Cela peut impacter les formations liées.");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            typeFormationDAO.delete(type.getId());
            loadData();
        }
    }
}
