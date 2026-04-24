package com.gestion.formation.controllers;

import com.gestion.formation.dao.FormationDAO;
import com.gestion.formation.dao.SalleDAO;
import com.gestion.formation.dao.SessionDAO;
import com.gestion.formation.models.Formation;
import com.gestion.formation.models.Salle;
import com.gestion.formation.models.Session;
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
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class SessionsController implements Initializable {

    @FXML private Label lblCount;
    @FXML private FlowPane cardsPane;
    @FXML private Button btnAjouter;

    private SessionDAO sessionDAO = new SessionDAO();
    private ObservableList<Session> sessionsList;
    private boolean isFormateur;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        isFormateur = SessionUtilisateur.getInstance().isFormateur();
        if (btnAjouter != null) btnAjouter.setVisible(!isFormateur);
        loadData();
    }

    private void loadData() {
        sessionsList = FXCollections.observableArrayList(sessionDAO.getAll());
        lblCount.setText(sessionsList.size() + " session(s)");
        buildCards();
    }

    private void buildCards() {
        cardsPane.getChildren().clear();
        for (Session s : sessionsList) {
            cardsPane.getChildren().add(createSessionCard(s));
        }
        if (sessionsList.isEmpty()) {
            Label lbl = new Label("Aucune session pour le moment.");
            lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px;");
            cardsPane.getChildren().add(lbl);
        }
    }

    private VBox createSessionCard(Session session) {
        VBox card = new VBox(0);
        card.setPrefWidth(290);
        card.setMaxWidth(290);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.09), 14, 0, 0, 4);" +
            "-fx-cursor: hand;"
        );

        // Bande colorée selon statut
        String statut = session.getStatut() != null ? session.getStatut() : "Planifiée";
        String couleur = getStatutColor(statut);

        Region topBar = new Region();
        topBar.setPrefHeight(6);
        topBar.setStyle("-fx-background-color: " + couleur + "; -fx-background-radius: 16 16 0 0;");

        // Corps de la carte
        VBox body = new VBox(12);
        body.setPadding(new Insets(18, 20, 18, 20));

        // Header : Formation + Badge statut
        HBox headerRow = new HBox(8);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label lblFormation = new Label(session.getNomFormation() != null ? session.getNomFormation() : "—");
        lblFormation.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        lblFormation.setWrapText(true);
        lblFormation.setMaxWidth(160);
        HBox.setHgrow(lblFormation, Priority.ALWAYS);

        Label badgeStatut = new Label(statut);
        badgeStatut.setStyle(
            "-fx-background-color: " + getStatutBg(statut) + ";" +
            "-fx-text-fill: " + couleur + ";" +
            "-fx-padding: 3 10;" +
            "-fx-background-radius: 10;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        headerRow.getChildren().addAll(lblFormation, badgeStatut);

        // Séparateur
        Separator sep = new Separator();
        sep.setStyle("-fx-opacity: 0.4;");

        // Infos
        VBox infos = new VBox(8);

        // Salle
        HBox salleRow = infoRow("🏛", session.getNomSalle() != null ? session.getNomSalle() : "—", "#475569");

        // Dates
        String dates = (session.getDateDebut() != null ? session.getDateDebut() : "?") +
                       "  →  " +
                       (session.getDateFin() != null ? session.getDateFin() : "?");
        HBox datesRow = infoRow("📅", dates, "#475569");

        infos.getChildren().addAll(salleRow, datesRow);

        // Actions (Admin seulement)
        HBox actionsRow = new HBox(10);
        actionsRow.setAlignment(Pos.CENTER_RIGHT);

        if (!isFormateur) {
            Button btnEdit = createActionBtn("✏️", "#eff6ff", "#2563eb");
            Button btnDel  = createActionBtn("🗑", "#fff1f2", "#e11d48");

            btnEdit.setOnAction(e -> showDialog(session));
            btnDel.setOnAction(e -> handleSupprimer(session));

            actionsRow.getChildren().addAll(btnEdit, btnDel);
        }

        body.getChildren().addAll(headerRow, sep, infos, actionsRow);
        card.getChildren().addAll(topBar, body);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(37,99,235,0.18), 20, 0, 0, 6);" +
            "-fx-cursor: hand;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.09), 14, 0, 0, 4);" +
            "-fx-cursor: hand;"
        ));

        return card;
    }

    private HBox infoRow(String emoji, String text, String color) {
        Label icon = new Label(emoji);
        icon.setStyle("-fx-font-size: 13px;");
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + color + ";");
        lbl.setWrapText(true);
        HBox row = new HBox(8, icon, lbl);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Button createActionBtn(String text, String bg, String fg) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + fg + ";" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 6 12;" +
            "-fx-font-size: 13px;" +
            "-fx-cursor: hand;"
        );
        return btn;
    }

    private String getStatutColor(String statut) {
        if (statut == null) return "#2563eb";
        return switch (statut.toLowerCase()) {
            case "terminée", "terminee" -> "#16a34a";
            case "en cours" -> "#d97706";
            default -> "#2563eb";
        };
    }

    private String getStatutBg(String statut) {
        if (statut == null) return "#eff6ff";
        return switch (statut.toLowerCase()) {
            case "terminée", "terminee" -> "#dcfce7";
            case "en cours" -> "#fef3c7";
            default -> "#eff6ff";
        };
    }

    @FXML
    void handleAjouterModal(ActionEvent event) {
        if (isFormateur) return;
        showDialog(null);
    }

    private void showDialog(Session session) {
        boolean isNew = (session == null);

        ComboBox<Formation> cbFormation = new ComboBox<>();
        cbFormation.setPromptText("Sélectionner Formation");
        FormationDAO formationDAO = new FormationDAO();
        cbFormation.setItems(FXCollections.observableArrayList(formationDAO.getAll()));
        cbFormation.setConverter(new StringConverter<Formation>() {
            @Override public String toString(Formation f) { return f == null ? "" : f.getTitre(); }
            @Override public Formation fromString(String string) { return null; }
        });

        ComboBox<Salle> cbSalle = new ComboBox<>();
        cbSalle.setPromptText("Sélectionner Salle");
        SalleDAO salleDAO = new SalleDAO();
        cbSalle.setItems(FXCollections.observableArrayList(salleDAO.getAll()));
        cbSalle.setConverter(new StringConverter<Salle>() {
            @Override public String toString(Salle s) { return s == null ? "" : s.getNom() + " (Cap: " + s.getCapacite() + ")"; }
            @Override public Salle fromString(String string) { return null; }
        });

        TextField txtDateDebut = new TextField(); txtDateDebut.setPromptText("AAAA-MM-JJ");
        TextField txtDateFin   = new TextField(); txtDateFin.setPromptText("AAAA-MM-JJ");
        ComboBox<String> cbStatut = new ComboBox<>();
        cbStatut.getItems().addAll("Planifiée", "En cours", "Terminée");
        cbStatut.setValue("Planifiée");

        if (!isNew) {
            cbFormation.getItems().stream().filter(f -> f.getId() == session.getFormationId()).findFirst().ifPresent(cbFormation::setValue);
            cbSalle.getItems().stream().filter(s -> s.getId() == session.getSalleId()).findFirst().ifPresent(cbSalle::setValue);
            txtDateDebut.setText(session.getDateDebut());
            txtDateFin.setText(session.getDateFin());
            cbStatut.setValue(session.getStatut());
        }

        DialogUtils.styleInput(cbFormation); DialogUtils.styleInput(cbSalle);
        DialogUtils.styleInput(txtDateDebut); DialogUtils.styleInput(txtDateFin);
        DialogUtils.styleInput(cbStatut);

        VBox form = new VBox(16);
        form.setPadding(new Insets(24, 28, 24, 28));
        form.setStyle("-fx-background-color: white;");

        HBox row1 = new HBox(16, DialogUtils.formField("Formation *", cbFormation), DialogUtils.formField("Salle *", cbSalle));
        row1.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        HBox row2 = new HBox(16, DialogUtils.formField("Date de début *", txtDateDebut), DialogUtils.formField("Date de fin *", txtDateFin));
        row2.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        form.getChildren().addAll(row1, row2, DialogUtils.formField("Statut", cbStatut));

        Dialog<Session> dialog = DialogUtils.createStyledDialog(
            isNew ? "Nouvelle Session" : "Modifier Session",
            isNew ? "Planifier une nouvelle session" : "Modifier la session", form
        );

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (cbFormation.getValue() == null || cbSalle.getValue() == null) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "Sélectionnez la formation et la salle.");
                    return null;
                }
                if (txtDateDebut.getText().trim().isEmpty() || txtDateFin.getText().trim().isEmpty()) {
                    DialogUtils.showAlert(Alert.AlertType.WARNING, "Champs requis", "Les dates sont obligatoires.");
                    return null;
                }
                return new Session(isNew ? 0 : session.getId(), cbFormation.getValue().getId(),
                    cbSalle.getValue().getId(), txtDateDebut.getText().trim(),
                    txtDateFin.getText().trim(), cbStatut.getValue() != null ? cbStatut.getValue() : "Planifiée");
            }
            return null;
        });

        dialog.showAndWait().ifPresent(res -> {
            if (isNew) { sessionDAO.add(res); DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Session créée !"); }
            else       { sessionDAO.update(res); DialogUtils.showAlert(Alert.AlertType.INFORMATION, "Succès", "✅ Session modifiée !"); }
            loadData();
        });
    }

    private void handleSupprimer(Session s) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cette session ?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            sessionDAO.delete(s.getId());
            loadData();
        }
    }
}
