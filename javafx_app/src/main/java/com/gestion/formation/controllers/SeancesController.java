package com.gestion.formation.controllers;

import com.gestion.formation.dao.SeanceDAO;
import com.gestion.formation.dao.SessionDAO;
import com.gestion.formation.dao.GroupeDAO;
import com.gestion.formation.models.Seance;
import com.gestion.formation.models.Session;
import com.gestion.formation.models.Groupe;
import com.gestion.formation.utils.DialogUtils;
import com.gestion.formation.utils.SessionUtilisateur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class SeancesController implements Initializable {

    @FXML private Label lblCount;
    @FXML private FlowPane cardsPane;
    @FXML private Button btnAjouter;

    private SeanceDAO seanceDAO = new SeanceDAO();
    private ObservableList<Seance> seanceList;
    private boolean isFormateur;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        isFormateur = SessionUtilisateur.getInstance().isFormateur();
        if (btnAjouter != null) btnAjouter.setVisible(!isFormateur);
        loadData();
    }

    private void loadData() {
        seanceList = FXCollections.observableArrayList(seanceDAO.getAll());
        lblCount.setText(seanceList.size() + " séance(s)");
        buildCards();
    }

    private void buildCards() {
        cardsPane.getChildren().clear();
        for (Seance s : seanceList) {
            cardsPane.getChildren().add(createSeanceCard(s));
        }
        if (seanceList.isEmpty()) {
            Label lbl = new Label("Aucune séance planifiée.");
            lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px;");
            cardsPane.getChildren().add(lbl);
        }
    }

    private VBox createSeanceCard(Seance seance) {
        VBox card = new VBox(0);
        card.setPrefWidth(220);
        card.setMaxWidth(220);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.09), 14, 0, 0, 4);" +
            "-fx-cursor: hand;"
        );

        // Bande bleue en haut
        Region topBar = new Region();
        topBar.setPrefHeight(5);
        topBar.setStyle("-fx-background-color: #7c3aed; -fx-background-radius: 16 16 0 0;");

        // Corps
        VBox body = new VBox(10);
        body.setPadding(new Insets(16, 18, 16, 18));

        // Badge date
        String date = seance.getDateSeance() != null ? seance.getDateSeance() : "—";
        Label lblDate = new Label("📅  " + date);
        lblDate.setStyle(
            "-fx-background-color: #f3e8ff;" +
            "-fx-text-fill: #7c3aed;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 5 12;" +
            "-fx-background-radius: 10;"
        );

        // Formation
        String formation = seance.getNomFormation() != null ? seance.getNomFormation() : "—";
        Label lblFormation = new Label(formation);
        lblFormation.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        lblFormation.setWrapText(true);

        // Séparateur
        Separator sep = new Separator();
        sep.setStyle("-fx-opacity: 0.4;");

        // Groupe
        String groupe = seance.getNomGroupe() != null && !seance.getNomGroupe().isEmpty() ? seance.getNomGroupe() : "Groupe général";
        Label lblGroupe = new Label("👥  " + groupe);
        lblGroupe.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        // Horaire
        String debut = seance.getHeureDebut() != null ? seance.getHeureDebut() : "?";
        String fin   = seance.getHeureFin()   != null ? seance.getHeureFin()   : "?";
        Label lblHoraire = new Label("⏰  " + debut + "  →  " + fin);
        lblHoraire.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-font-weight: bold;");

        // Actions
        HBox actionsRow = new HBox(8);
        actionsRow.setAlignment(Pos.CENTER_RIGHT);

        if (!isFormateur) {
            Button btnEdit = new Button("✏️");
            btnEdit.setStyle(
                "-fx-background-color: #eff6ff; -fx-text-fill: #2563eb;" +
                "-fx-background-radius: 8; -fx-padding: 5 10; -fx-font-size: 13px; -fx-cursor: hand;"
            );
            Button btnDel = new Button("🗑");
            btnDel.setStyle(
                "-fx-background-color: #fff1f2; -fx-text-fill: #e11d48;" +
                "-fx-background-radius: 8; -fx-padding: 5 10; -fx-font-size: 13px; -fx-cursor: hand;"
            );
            btnEdit.setOnAction(e -> showDialog(seance));
            btnDel.setOnAction(e -> handleSupprimer(seance));
            actionsRow.getChildren().addAll(btnEdit, btnDel);
        }

        body.getChildren().addAll(lblDate, lblFormation, lblGroupe, sep, lblHoraire, actionsRow);
        card.getChildren().addAll(topBar, body);

        // Hover
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.2), 20, 0, 0, 6);" +
            "-fx-cursor: hand;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.09), 14, 0, 0, 4);" +
            "-fx-cursor: hand;"
        ));

        return card;
    }

    @FXML
    void handleAjouterModal(ActionEvent event) {
        if (isFormateur) return;
        showDialog(null);
    }

    private void showDialog(Seance seance) {
        boolean isNew = (seance == null);

        ComboBox<Session> cbSession = new ComboBox<>();
        SessionDAO sessionDAO = new SessionDAO();
        cbSession.setItems(FXCollections.observableArrayList(sessionDAO.getAll()));
        cbSession.setConverter(new StringConverter<Session>() {
            @Override public String toString(Session s) { return s == null ? "" : "Session " + s.getId() + " - " + s.getNomFormation(); }
            @Override public Session fromString(String string) { return null; }
        });

        ComboBox<Groupe> cbGroupe = new ComboBox<>();
        cbGroupe.setPromptText("Sélectionner Groupe (Optionnel)");
        GroupeDAO groupeDAO = new GroupeDAO();
        cbGroupe.setConverter(new StringConverter<Groupe>() {
            @Override public String toString(Groupe g) { return g == null ? "" : g.getNom(); }
            @Override public Groupe fromString(String s) { return null; }
        });

        cbSession.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) cbGroupe.setItems(FXCollections.observableArrayList(groupeDAO.getAllBySession(newVal.getId())));
            else cbGroupe.getItems().clear();
        });

        TextField txtDate  = new TextField(); txtDate.setPromptText("AAAA-MM-JJ");
        TextField txtDebut = new TextField(); txtDebut.setPromptText("HH:mm");
        TextField txtFin   = new TextField(); txtFin.setPromptText("HH:mm");

        if (!isNew) {
            cbSession.getItems().stream().filter(s -> s.getId() == seance.getSessionId()).findFirst().ifPresent(s -> {
                cbSession.setValue(s);
                cbGroupe.setItems(FXCollections.observableArrayList(groupeDAO.getAllBySession(s.getId())));
                if (seance.getGroupeId() > 0) cbGroupe.getItems().stream().filter(g -> g.getId() == seance.getGroupeId()).findFirst().ifPresent(cbGroupe::setValue);
            });
            txtDate.setText(seance.getDateSeance());
            txtDebut.setText(seance.getHeureDebut());
            txtFin.setText(seance.getHeureFin());
        }

        DialogUtils.styleInput(cbSession);
        DialogUtils.styleInput(cbGroupe);
        DialogUtils.styleInput(txtDate); DialogUtils.styleInput(txtDebut); DialogUtils.styleInput(txtFin);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox heuresRow = new HBox(16, DialogUtils.formField("Heure début *", txtDebut), DialogUtils.formField("Heure fin *", txtFin));
        heuresRow.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        form.getChildren().addAll(
            DialogUtils.formField("Session *", cbSession),
            DialogUtils.formField("Groupe", cbGroupe),
            DialogUtils.formField("Date de la séance *", txtDate),
            heuresRow
        );

        Dialog<Seance> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouvelle Séance" : "Modifier Séance",
            isNew ? "Associer un cours à une session" : "Modifier les horaires", form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (cbSession.getValue() == null || txtDate.getText().trim().isEmpty() || txtDebut.getText().trim().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "Veuillez remplir tous les champs obligatoires.");
                    return null;
                }
                int gId = cbGroupe.getValue() != null ? cbGroupe.getValue().getId() : 0;
                return new Seance(isNew ? 0 : seance.getId(), cbSession.getValue().getId(), gId,
                    txtDate.getText().trim(), txtDebut.getText().trim(), txtFin.getText().trim());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(res -> {
            if (isNew) { seanceDAO.add(res);    DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Séance ajoutée !"); }
            else       { seanceDAO.update(res); DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Séance modifiée !"); }
            loadData();
        });
    }

    private void handleSupprimer(Seance s) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cette séance ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            seanceDAO.delete(s.getId());
            loadData();
        }
    }
}
