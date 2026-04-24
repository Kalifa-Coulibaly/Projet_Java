package com.gestion.formation.controllers;

import com.gestion.formation.utils.Database;
import com.gestion.formation.utils.SessionUtilisateur;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;

public class HomeFormateurController implements Initializable {

    @FXML private Label lblBienvenue;
    @FXML private Label lblMesSessions;
    @FXML private Label lblMesSeances;
    @FXML private Label lblPresences;
    @FXML private Label lblApprenants;
    @FXML private VBox vboxProchaines;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        var user = SessionUtilisateur.getInstance().getUtilisateur();
        if (user != null) {
            lblBienvenue.setText("Bonjour, " + user.getNomComplet() + " 👋");
        }
        loadStats();
        loadProchaines();
    }

    private void loadStats() {
        // Pour l'instant on affiche les stats globales
        // Dans une version avancée, on filtrerait par formateur connecté
        lblMesSessions.setText(String.valueOf(getCount("SELECT COUNT(*) FROM sessions")));
        lblMesSeances.setText(String.valueOf(getCount("SELECT COUNT(*) FROM seances")));
        lblPresences.setText(String.valueOf(getCount("SELECT COUNT(*) FROM presences WHERE est_present = true")));
        lblApprenants.setText(String.valueOf(getCount("SELECT COUNT(DISTINCT apprenant_id) FROM inscriptions")));
    }

    private int getCount(String sql) {
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("HomeFormateur: " + e.getMessage());
        }
        return 0;
    }

    private void loadProchaines() {
        vboxProchaines.getChildren().clear();
        String sql = "SELECT s.date_seance, s.heure_debut, s.heure_fin, f.titre " +
                     "FROM seances s " +
                     "JOIN sessions sess ON s.session_id = sess.id " +
                     "JOIN formations f ON sess.formation_id = f.id " +
                     "WHERE s.date_seance >= CURDATE() " +
                     "ORDER BY s.date_seance ASC LIMIT 5";
        boolean hasData = false;
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                hasData = true;
                vboxProchaines.getChildren().add(
                    createSeanceItem(rs.getString("titre"), rs.getString("date_seance"),
                        rs.getString("heure_debut"), rs.getString("heure_fin"))
                );
            }
        } catch (Exception e) {
            System.err.println("HomeFormateur prochaines: " + e.getMessage());
        }

        if (!hasData) {
            Label lbl = new Label("Aucune séance prévue pour le moment.");
            lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px; -fx-padding: 10;");
            vboxProchaines.getChildren().add(lbl);
        }
    }

    private HBox createSeanceItem(String formation, String date, String debut, String fin) {
        HBox hbox = new HBox();
        hbox.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 8; -fx-padding: 12 16;");
        hbox.setAlignment(Pos.CENTER_LEFT);

        // Badge date
        Label badgeDate = new Label(date);
        badgeDate.setStyle("-fx-background-color: #eff6ff; -fx-text-fill: #2563eb; -fx-font-weight: bold; " +
                           "-fx-background-radius: 8; -fx-padding: 4 10; -fx-font-size: 12px;");

        VBox vboxTexte = new VBox(3);
        Label lblFormation = new Label(formation);
        lblFormation.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 13px;");
        Label lblHoraire = new Label("⏱  " + debut + " → " + fin);
        lblHoraire.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        vboxTexte.getChildren().addAll(lblFormation, lblHoraire);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        hbox.getChildren().addAll(badgeDate, new Region() {{ setPrefWidth(14); }}, vboxTexte, spacer);
        return hbox;
    }
}
