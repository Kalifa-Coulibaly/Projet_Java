package com.gestion.formation.controllers;

import com.gestion.formation.dao.FormationDAO;
import com.gestion.formation.dao.TypeFormationDAO;
import com.gestion.formation.models.Formation;
import com.gestion.formation.models.TypeFormation;
import com.gestion.formation.utils.DialogUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.util.Callback;
import javafx.util.StringConverter;
import javafx.geometry.Pos;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class FormationController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Formation> tableView;
    @FXML private TableColumn<Formation, String> colTitre;
    @FXML private TableColumn<Formation, String> colDescription;
    @FXML private TableColumn<Formation, Integer> colDuree;
    @FXML private TableColumn<Formation, Double> colPrix;
    @FXML private TableColumn<Formation, Integer> colTypeId;
    @FXML private TableColumn<Formation, Void> colActions;

    private FormationDAO formationDAO = new FormationDAO();
    private ObservableList<Formation> formationsList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        formationsList = FXCollections.observableArrayList(formationDAO.getAll());
        tableView.setItems(formationsList);
        lblCount.setText(formationsList.size() + " formation(s)");
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Formation, Void>, TableCell<Formation, Void>> cellFactory = param -> new TableCell<>() {
            private final Button btnDetails = new Button();
            private final Button btnEdit   = new Button();
            private final Button btnDelete = new Button();
            private final HBox pane = new HBox(8, btnDetails, btnEdit, btnDelete);

            {
                pane.setAlignment(Pos.CENTER_LEFT);

                SVGPath detailsIcon = new SVGPath();
                detailsIcon.setContent("M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z");
                detailsIcon.setFill(javafx.scene.paint.Color.web("#3b82f6"));
                btnDetails.setGraphic(detailsIcon);
                btnDetails.getStyleClass().add("action-btn");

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

                btnDetails.setOnAction(e -> showDetails(getTableView().getItems().get(getIndex())));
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

    private void showDialog(Formation formation) {
        boolean isNew = (formation == null);

        // Champs du formulaire
        TextField txtTitre = new TextField();
        txtTitre.setPromptText("Ex: React.js Fullstack");
        txtTitre.setPrefWidth(400);

        TextArea txtDescription = new TextArea();
        txtDescription.setPromptText("Décrivez la formation...");
        txtDescription.setPrefRowCount(3);
        txtDescription.setWrapText(true);

        TextField txtDuree = new TextField();
        txtDuree.setPromptText("Ex: 40");

        TextField txtPrix = new TextField();
        txtPrix.setPromptText("Ex: 3500.00");

        if (!isNew) {
            txtTitre.setText(formation.getTitre());
            txtDescription.setText(formation.getDescription());
            txtDuree.setText(String.valueOf(formation.getDureeHeures()));
            txtPrix.setText(String.valueOf(formation.getPrix()));
        }

        // Appliquer les styles
        DialogUtils.styleInput(txtTitre);
        DialogUtils.styleInput(txtDescription);
        DialogUtils.styleInput(txtDuree);
        DialogUtils.styleInput(txtPrix);

        // ComboBox Type de Formation
        ComboBox<TypeFormation> cbType = new ComboBox<>();
        TypeFormationDAO typeFormationDAO = new TypeFormationDAO();
        List<TypeFormation> types = typeFormationDAO.getAll();
        cbType.setItems(FXCollections.observableArrayList(types));
        cbType.setConverter(new StringConverter<TypeFormation>() {
            @Override public String toString(TypeFormation t) { return t == null ? "-- Aucun type --" : t.getNom(); }
            @Override public TypeFormation fromString(String s) { return null; }
        });
        cbType.setPromptText("Choisir un type de formation...");
        DialogUtils.styleInput(cbType);

        if (!isNew && formation.getTypeId() != 0) {
            types.stream().filter(t -> t.getId() == formation.getTypeId()).findFirst().ifPresent(cbType::setValue);
        }

        // Assemblage du formulaire
        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox dureeePrixRow = new HBox(16,
            DialogUtils.formField("Durée (heures) *", txtDuree),
            DialogUtils.formField("Prix (€) *", txtPrix)
        );
        dureeePrixRow.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));

        form.getChildren().addAll(
            DialogUtils.formField("Titre de la formation *", txtTitre),
            DialogUtils.formField("Description", txtDescription),
            dureeePrixRow,
            DialogUtils.formField("Type de formation", cbType)
        );



        // Création du dialogue stylisé
        Dialog<Formation> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouvelle Formation" : "Modifier Formation",
            isNew ? "Remplissez les informations de la formation" : "Modifiez les informations",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (txtTitre.getText().trim().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "Le titre est obligatoire.");
                    return null;
                }
                if (txtDuree.getText().trim().isEmpty() || txtPrix.getText().trim().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "Durée et Prix sont obligatoires.");
                    return null;
                }
                try {
                    int duree = Integer.parseInt(txtDuree.getText().trim());
                    double prix = Double.parseDouble(txtPrix.getText().trim().replace(",", "."));
                    int typeId = cbType.getValue() != null ? cbType.getValue().getId() : 0;
                    return new Formation(
                        isNew ? 0 : formation.getId(),
                        txtTitre.getText().trim(),
                        txtDescription.getText().trim(),
                        duree, prix, typeId
                    );
                } catch (NumberFormatException e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Format invalide", "Durée doit être un entier, Prix un nombre décimal.");
                    return null;
                }
            }
            return null;
        });

        Optional<Formation> result = dialog.showAndWait();
        result.ifPresent(f -> {
            if (isNew) {
                formationDAO.add(f);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Formation ajoutée avec succès !");
            } else {
                formationDAO.update(f);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Formation modifiée avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Formation formation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmer la suppression");
        alert.setHeaderText(null);
        alert.setContentText("Supprimer la formation \"" + formation.getTitre() + "\" ?\nCette action est irréversible.");

        String css = DialogUtils.class.getResource("/com/gestion/formation/css/modal.css") != null
            ? DialogUtils.class.getResource("/com/gestion/formation/css/modal.css").toExternalForm() : null;
        if (css != null) alert.getDialogPane().getStylesheets().add(css);

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            formationDAO.delete(formation.getId());
            loadData();
        }
    }

    private void showDetails(Formation formation) {
        VBox contenu = new VBox(15);
        contenu.setPadding(new Insets(20));
        contenu.setStyle("-fx-background-color: white;");

        Label lblTitre = new Label("🎓 Formation : " + formation.getTitre());
        lblTitre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        
        com.gestion.formation.dao.SessionDAO sessionDAO = new com.gestion.formation.dao.SessionDAO();
        com.gestion.formation.dao.GroupeDAO groupeDAO = new com.gestion.formation.dao.GroupeDAO();
        
        List<com.gestion.formation.models.Session> sessions = sessionDAO.getAll().stream()
            .filter(s -> s.getFormationId() == formation.getId()).toList();

        if (sessions.isEmpty()) {
            Label lblVide = new Label("Aucune session planifiée pour cette formation.");
            lblVide.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic;");
            contenu.getChildren().addAll(lblTitre, lblVide);
        } else {
            contenu.getChildren().add(lblTitre);
            for (com.gestion.formation.models.Session sess : sessions) {
                VBox sessionCard = new VBox(5);
                sessionCard.setStyle("-fx-background-color: #f8fafc; -fx-padding: 10; -fx-background-radius: 8; -fx-border-color: #e2e8f0; -fx-border-radius: 8;");
                Label lblSess = new Label("📅 Session n°" + sess.getId() + " - " + sess.getDateDebut() + " au " + sess.getDateFin());
                lblSess.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
                sessionCard.getChildren().add(lblSess);

                List<com.gestion.formation.models.Groupe> groupes = groupeDAO.getAllBySession(sess.getId());
                if (groupes.isEmpty()) {
                    Label lg = new Label("  ↳ Aucun groupe");
                    lg.setStyle("-fx-text-fill: #94a3b8;");
                    sessionCard.getChildren().add(lg);
                } else {
                    for (com.gestion.formation.models.Groupe g : groupes) {
                        Label lg = new Label("  ↳ Groupe : " + g.getNom());
                        lg.setStyle("-fx-text-fill: #475569;");
                        sessionCard.getChildren().add(lg);
                    }
                }
                contenu.getChildren().add(sessionCard);
            }
        }

        ScrollPane scrollPane = new ScrollPane(contenu);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(300);

        VBox dialogContent = new VBox(scrollPane);
        Dialog<Void> dialog = DialogUtils.createStyledDialog("Détails de la Formation", "Hiérarchie: Sessions et Groupes", dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }
}
