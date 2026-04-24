package com.gestion.formation.controllers;

import com.gestion.formation.dao.ApprenantDAO;
import com.gestion.formation.dao.PresenceDAO;
import com.gestion.formation.dao.SessionDAO;
import com.gestion.formation.models.Apprenant;
import com.gestion.formation.models.Presence;
import com.gestion.formation.models.Session;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import com.gestion.formation.utils.SessionUtilisateur;
import java.util.Optional;
import java.util.ResourceBundle;

public class PresencesController implements Initializable {

    @FXML private Label            lblCount;
    @FXML private VBox             listPane;
    @FXML private ComboBox<Session> cbSessionFilter;
    @FXML private DatePicker       dpDateFilter;
    @FXML private TextField        txtSearch;

    private final ApprenantDAO apprenantDAO = new ApprenantDAO();
    private final PresenceDAO  presenceDAO  = new PresenceDAO();
    private final SessionDAO   sessionDAO   = new SessionDAO();

    private List<Apprenant> allApprenants;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initFilters();
        allApprenants = apprenantDAO.getAll();
        lblCount.setText(allApprenants.size() + " élève(s)");
        loadPointageList();
    }

    private void initFilters() {
        // Init Combobox Sessions
        List<Session> sessions = sessionDAO.getAll();
        cbSessionFilter.setItems(FXCollections.observableArrayList(sessions));
        cbSessionFilter.setConverter(new StringConverter<Session>() {
            @Override public String toString(Session s) { return s == null ? "" : "Session " + s.getId() + " - " + s.getNomFormation(); }
            @Override public Session fromString(String s) { return null; }
        });
        
        if (!sessions.isEmpty()) {
            cbSessionFilter.setValue(sessions.get(0));
        }

        // Init Date
        dpDateFilter.setValue(LocalDate.now());

        // Initialiser la recherche
        txtSearch.textProperty().addListener((obs, oldV, newV) -> loadPointageList());

        // Listeners
        cbSessionFilter.valueProperty().addListener((obs, oldV, newV) -> loadPointageList());
        dpDateFilter.valueProperty().addListener((obs, oldV, newV) -> loadPointageList());
    }

    private void loadPointageList() {
        listPane.getChildren().clear();

        Session sessionChoice = cbSessionFilter.getValue();
        LocalDate dateChoice  = dpDateFilter.getValue();

        if (sessionChoice == null || dateChoice == null) {
            Label lbl = new Label("Veuillez sélectionner une session et une date pour commencer le pointage.");
            lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px; -fx-padding: 20;");
            listPane.getChildren().add(lbl);
            return;
        }

        if (!SessionUtilisateur.getInstance().isFormateur()) {
            Label lblNotice = new Label("🔒 Mode d'affichage Admin : Modification refusée (action réservée aux formateurs).");
            lblNotice.setStyle("-fx-text-fill: #b45309; -fx-background-color: #fef3c7; -fx-padding: 10 20; -fx-background-radius: 8; -fx-font-weight: bold;");
            listPane.getChildren().add(lblNotice);
        }

        // Récupérer toutes les présences et filtrer pour la session et date choisies
        List<Presence> allPresences = presenceDAO.getAll();
        String dateStr = dateChoice.toString();
        String searchStr = txtSearch.getText() != null ? txtSearch.getText().toLowerCase().trim() : "";

        int count = 0;
        for (Apprenant apprenant : allApprenants) {
            String nomComplet = (apprenant.getPrenom() + " " + apprenant.getNom()).toLowerCase();
            if (!searchStr.isEmpty() && !nomComplet.contains(searchStr)) continue;

            // Chercher s'il a déjà été pointé
            Optional<Presence> existingP = allPresences.stream()
                .filter(p -> p.getApprenantId() == apprenant.getId() && 
                             p.getSessionId() == sessionChoice.getId() && 
                             dateStr.equals(p.getDateCours()))
                .findFirst();

            listPane.getChildren().add(createApprenantRow(apprenant, sessionChoice.getId(), dateStr, existingP));
            count++;
        }
        
        lblCount.setText(count + " élève(s)");
    }

    private HBox createApprenantRow(Apprenant apprenant, int sessionId, String dateStr, Optional<Presence> optPresence) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 20, 14, 20));
        row.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 10, 0, 0, 3);"
        );

        // ── Avatar
        String nomComplet = apprenant.getPrenom() + " " + apprenant.getNom();
        String initiale   = nomComplet.trim().isEmpty() ? "?" : String.valueOf(nomComplet.trim().charAt(0)).toUpperCase();

        StackPane avatar = new StackPane();
        avatar.setMinSize(44, 44);
        avatar.setMaxSize(44, 44);
        avatar.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 50;");
        Label lblInitiale = new Label(initiale);
        lblInitiale.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2563eb;");
        avatar.getChildren().add(lblInitiale);

        // ── Infos
        VBox infoBox = new VBox(3);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label lblNom = new Label(nomComplet);
        lblNom.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label lblEmail = new Label("Email : " + (apprenant.getEmail() != null ? apprenant.getEmail() : "Non renseigné"));
        lblEmail.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        infoBox.getChildren().addAll(lblNom, lblEmail);

        // ── Statut actuel
        boolean isPresent = optPresence.isPresent() && "Présent".equalsIgnoreCase(optPresence.get().getStatut());
        boolean isAbsent  = optPresence.isPresent() && "Absent".equalsIgnoreCase(optPresence.get().getStatut());

        boolean isFormateur = SessionUtilisateur.getInstance().isFormateur();
        
        if (isFormateur) {
            // ── Boutons pour Formateur
            Button btnPresent = new Button("✅  Présent");
            Button btnAbsent  = new Button("❌  Absent");

            stylePresenceBtn(btnPresent, isPresent,  "#16a34a", "#dcfce7", "#f0fdf4");
            stylePresenceBtn(btnAbsent,  isAbsent,   "#dc2626", "#fee2e2", "#fff1f2");

            btnPresent.setOnAction(e -> {
                markPresence(apprenant.getId(), sessionId, dateStr, "Présent", optPresence);
            });

            btnAbsent.setOnAction(e -> {
                markPresence(apprenant.getId(), sessionId, dateStr, "Absent", optPresence);
            });

            HBox btnGroup = new HBox(12, btnPresent, btnAbsent);
            btnGroup.setAlignment(Pos.CENTER_RIGHT);
            row.getChildren().addAll(avatar, infoBox, btnGroup);
        } else {
            // ── Vue Admin : Badge statique
            Label badgeStatut = new Label("Non renseigné");
            if (isPresent) {
                badgeStatut.setText("✅ Présent");
                badgeStatut.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #16a34a; -fx-padding: 6 16; -fx-background-radius: 20; -fx-font-weight: bold; -fx-border-color: #16a34a; -fx-border-radius: 20;");
            } else if (isAbsent) {
                badgeStatut.setText("❌ Absent");
                badgeStatut.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #dc2626; -fx-padding: 6 16; -fx-background-radius: 20; -fx-font-weight: bold; -fx-border-color: #dc2626; -fx-border-radius: 20;");
            } else {
                badgeStatut.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #94a3b8; -fx-padding: 6 16; -fx-background-radius: 20; -fx-font-weight: bold;");
            }
            HBox badgeGroup = new HBox(badgeStatut);
            badgeGroup.setAlignment(Pos.CENTER_RIGHT);
            row.getChildren().addAll(avatar, infoBox, badgeGroup);
        }

        // Hover effect
        row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(37,99,235,0.1), 12, 0, 0, 4);"));
        row.setOnMouseExited(e -> row.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 10, 0, 0, 3);"));
        
        return row;
    }

    private void markPresence(int apprenantId, int sessionId, String date, String status, Optional<Presence> optPresence) {
        if (optPresence.isPresent()) {
            Presence existing = optPresence.get();
            existing.setStatut(status);
            presenceDAO.update(existing);
        } else {
            Presence p = new Presence(0, apprenantId, sessionId, date, status);
            presenceDAO.add(p);
        }
        // Rafraîchir
        loadPointageList();
    }

    private void stylePresenceBtn(Button btn, boolean active, String activeColor, String activeBg, String inactiveBg) {
        if (active) {
            btn.setStyle(
                "-fx-background-color: " + activeBg + ";" +
                "-fx-text-fill: " + activeColor + ";" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 8 18;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: " + activeColor + ";" +
                "-fx-border-radius: 20;" +
                "-fx-border-width: 2;" +
                "-fx-effect: dropshadow(gaussian, " + activeColor + "44, 8, 0, 0, 2);"
            );
            
            // Effet de zoom léger sur le bouton actif au survol
            btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
            btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle() + "-fx-scale-x: 1.0; -fx-scale-y: 1.0;"));
            
        } else {
            btn.setStyle(
                "-fx-background-color: " + inactiveBg + ";" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 8 18;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 20;" +
                "-fx-border-width: 1.5;" +
                "-fx-opacity: 0.7;"
            );
            
            // Rendre le bouton plus visible au survol s'il n'est pas actif
            btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-opacity: 1.0; -fx-border-color: #cbd5e1;"));
            btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle() + "-fx-opacity: 0.7; -fx-border-color: #e2e8f0;"));
        }
    }
}
