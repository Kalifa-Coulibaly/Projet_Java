package com.gestion.formation.controllers;

import com.gestion.formation.dao.AttestationDAO;
import com.gestion.formation.models.Attestation;
import com.gestion.formation.dao.ApprenantDAO;
import com.gestion.formation.models.Apprenant;
import com.gestion.formation.dao.FormationDAO;
import com.gestion.formation.models.Formation;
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
import java.io.File;
import java.io.FileOutputStream;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.stage.FileChooser;

public class AttestationsController implements Initializable {

    @FXML private Label lblCount;
    @FXML private TableView<Attestation> tableView;
    @FXML private TableColumn<Attestation, String> colApprenant;
    @FXML private TableColumn<Attestation, String> colFormation;
    @FXML private TableColumn<Attestation, String> colDate;
    @FXML private TableColumn<Attestation, String> colStatut;
    @FXML private TableColumn<Attestation, Void>   colActions;

    private AttestationDAO attestationDAO = new AttestationDAO();
    private ObservableList<Attestation> attestationsList;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupStatutColumn();
        setupActionsColumn();
        loadData();
    }

    private void loadData() {
        attestationsList = FXCollections.observableArrayList(attestationDAO.getAll());
        tableView.setItems(attestationsList);
        lblCount.setText(attestationsList.size() + " attestation(s)");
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
                if (s.contains("délivrée") || s.contains("delivree")) {
                    lbl.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                } else {
                    lbl.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-padding: 4 14; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
                setGraphic(pane);
            }
        });
    }

    private void setupActionsColumn() {
        Callback<TableColumn<Attestation, Void>, TableCell<Attestation, Void>> cf = param -> new TableCell<>() {
            private final Button btnEdit = new Button();
            private final Button btnDelete = new Button();
            private final Button btnPrint = new Button();
            private final HBox pane = new HBox(10, btnPrint, btnEdit, btnDelete);

            {
                pane.setAlignment(Pos.CENTER_LEFT);
                
                SVGPath printIcon = new SVGPath();
                printIcon.setContent("M19 8H5c-1.66 0-3 1.34-3 3v6h4v4h12v-4h4v-6c0-1.66-1.34-3-3-3zm-3 11H8v-5h8v5zm3-7c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm-1-9H6v4h12V3z");
                printIcon.setFill(javafx.scene.paint.Color.web("#3b82f6"));
                btnPrint.setGraphic(printIcon); btnPrint.getStyleClass().add("action-btn");
                
                SVGPath editIcon = new SVGPath();
                editIcon.setContent("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z");
                editIcon.setFill(javafx.scene.paint.Color.web("#64748b"));
                btnEdit.setGraphic(editIcon); btnEdit.getStyleClass().add("action-btn");

                SVGPath deleteIcon = new SVGPath();
                deleteIcon.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
                deleteIcon.setFill(javafx.scene.paint.Color.web("#ef4444"));
                btnDelete.setGraphic(deleteIcon); btnDelete.getStyleClass().add("action-btn");

                btnPrint.setOnAction(e -> generatePDF(getTableView().getItems().get(getIndex())));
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

    private void showDialog(Attestation attestation) {
        boolean isNew = (attestation == null);

        ComboBox<Apprenant> cbApprenant = new ComboBox<>();
        cbApprenant.setPromptText("Sélectionner Apprenant");
        ApprenantDAO apprenantDAO = new ApprenantDAO();
        cbApprenant.setItems(FXCollections.observableArrayList(apprenantDAO.getAll()));
        cbApprenant.setConverter(new StringConverter<Apprenant>() {
            @Override
            public String toString(Apprenant a) { return a == null ? "" : a.getNom() + " " + a.getPrenom(); }
            @Override
            public Apprenant fromString(String s) { return null; }
        });

        ComboBox<Formation> cbFormation = new ComboBox<>();
        cbFormation.setPromptText("Sélectionner Formation");
        FormationDAO formationDAO = new FormationDAO();
        cbFormation.setItems(FXCollections.observableArrayList(formationDAO.getAll()));
        cbFormation.setConverter(new StringConverter<Formation>() {
            @Override
            public String toString(Formation f) { return f == null ? "" : f.getTitre(); }
            @Override
            public Formation fromString(String s) { return null; }
        });

        TextField txtDate = new TextField();
        txtDate.setPromptText("AAAA-MM-JJ");
        ComboBox<String> cbStatut = new ComboBox<>();
        cbStatut.getItems().addAll("Délivrée", "Préparée");

        if (!isNew) {
            cbApprenant.getItems().stream().filter(a -> a.getId() == attestation.getApprenantId()).findFirst().ifPresent(cbApprenant::setValue);
            cbFormation.getItems().stream().filter(f -> f.getId() == attestation.getFormationId()).findFirst().ifPresent(cbFormation::setValue);
            txtDate.setText(attestation.getDateEmission());
            cbStatut.setValue(attestation.getStatut());
        } else {
            cbStatut.setValue("Délivrée");
        }

        DialogUtils.styleInput(cbApprenant);
        DialogUtils.styleInput(cbFormation);
        DialogUtils.styleInput(txtDate);
        DialogUtils.styleInput(cbStatut);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox row1 = new HBox(16,
            DialogUtils.formField("Apprenant *", cbApprenant),
            DialogUtils.formField("Formation *", cbFormation)
        );
        row1.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        form.getChildren().addAll(
            row1,
            DialogUtils.formField("Date d'émission (AAAA-MM-JJ) *", txtDate),
            DialogUtils.formField("Statut de l'attestation", cbStatut)
        );

        Dialog<Attestation> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouvelle Attestation" : "Modifier Attestation",
            isNew ? "Générer une attestation de formation" : "Modifier les informations",
            form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    if (cbApprenant.getValue() == null || cbFormation.getValue() == null) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "L'apprenant et la formation sont obligatoires.");
                        return null;
                    }
                    int aId = cbApprenant.getValue().getId();
                    int fId = cbFormation.getValue().getId();
                    if (txtDate.getText().trim().isEmpty()) {
                        DialogUtils.showAlert(Alert.AlertType.WARNING, "Champ requis", "La date d'émission est obligatoire.");
                        return null;
                    }
                    return new Attestation(
                        isNew ? 0 : attestation.getId(),
                        aId, fId,
                        txtDate.getText().trim(),
                        cbStatut.getValue() != null ? cbStatut.getValue() : "Délivrée"
                    );
                } catch (Exception e) {
                    DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue.");
                    return null;
                }
            }
            return null;
        });

        Optional<Attestation> result = dialog.showAndWait();
        result.ifPresent(res -> {
            if (isNew) {
                attestationDAO.add(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Attestation créée avec succès !");
            } else {
                attestationDAO.update(res);
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Attestation modifiée avec succès !");
            }
            loadData();
        });
    }

    private void handleSupprimer(Attestation a) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cette attestation ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            attestationDAO.delete(a.getId());
            loadData();
        }
    }

    private void generatePDF(Attestation a) {
        String apprenantNom = "";
        String formationTitre = "";
        
        // Fetch explicit details (since a only has IDs possibly)
        Optional<Apprenant> app = new ApprenantDAO().getAll().stream().filter(ap -> ap.getId() == a.getApprenantId()).findFirst();
        if(app.isPresent()){ apprenantNom = app.get().getNom() + " " + app.get().getPrenom(); }
        Optional<Formation> form = new FormationDAO().getAll().stream().filter(f -> f.getId() == a.getFormationId()).findFirst();
        if(form.isPresent()){ formationTitre = form.get().getTitre(); }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le PDF");
        fileChooser.setInitialFileName("Attestation_" + apprenantNom.replace(" ", "_").trim() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        File file = fileChooser.showSaveDialog(tableView.getScene().getWindow());

        if (file != null) {
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
                Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 14);
                Font detailsFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);

                Paragraph title = new Paragraph("ATTESTATION DE RÉUSSITE\n\n", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);

                document.add(new Paragraph("\nLe Centre de Formation certifie par la présente que :", textFont));
                
                Paragraph nameP = new Paragraph(apprenantNom, detailsFont);
                nameP.setAlignment(Element.ALIGN_CENTER);
                document.add(new Paragraph("\n"));
                document.add(nameP);
                document.add(new Paragraph("\n"));

                document.add(new Paragraph("A suivi avec succès la formation professionnelle certifiante intitulée :", textFont));
                
                Paragraph formP = new Paragraph(formationTitre, detailsFont);
                formP.setAlignment(Element.ALIGN_CENTER);
                document.add(new Paragraph("\n"));
                document.add(formP);
                document.add(new Paragraph("\n\n"));

                Paragraph dateP = new Paragraph("Délivrée le : " + a.getDateEmission(), textFont);
                dateP.setAlignment(Element.ALIGN_RIGHT);
                document.add(dateP);

                Paragraph signature = new Paragraph("\n\n\nLa Direction", detailsFont);
                signature.setAlignment(Element.ALIGN_RIGHT);
                document.add(signature);

                document.close();
                DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ L'attestation a été enregistrée en PDF.");

            } catch (Exception e) {
                e.printStackTrace();
                DialogUtils.showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de générer le fichier PDF.");
            }
        }
    }
}
