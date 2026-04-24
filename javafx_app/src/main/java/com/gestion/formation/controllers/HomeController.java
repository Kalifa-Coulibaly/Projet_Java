package com.gestion.formation.controllers;

import com.gestion.formation.utils.Database;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.geometry.Pos;

import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class HomeController implements Initializable {

    @FXML
    private Label lblTotalApprenants;
    @FXML
    private Label lblTotalFormateurs;
    @FXML
    private Label lblTotalFormations;
    @FXML
    private Label lblTotalSessions;
    @FXML
    private Label lblTotalInscriptions;
    @FXML
    private Label lblTotalPaiements;
    @FXML
    private Label lblTotalAttestations;
    @FXML
    private Label lblTotalPresences;

    @FXML
    private VBox vboxInscriptions;
    @FXML
    private BarChart<String, Number> barChartInscriptions;
    @FXML
    private PieChart pieChartStatut;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadStatistics();
        loadRecentInscriptions();
        loadCharts();
    }

    private void loadStatistics() {
        lblTotalApprenants.setText(String.valueOf(getCount("apprenants")));
        lblTotalFormateurs.setText(String.valueOf(getCount("formateurs")));
        lblTotalFormations.setText(String.valueOf(getCount("formations")));
        lblTotalSessions.setText(String.valueOf(getCount("sessions")));
        lblTotalInscriptions.setText(String.valueOf(getCount("inscriptions")));
        lblTotalPaiements.setText(String.valueOf(getCount("paiements")));
        lblTotalAttestations.setText(String.valueOf(getCount("attestations")));
        lblTotalPresences.setText(String.valueOf(getCount("presences")));
    }

    private int getCount(String tableName) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Connection conn = Database.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            // Silently fail for tables that might not exist yet
            System.err.println("Info: Table " + tableName + " non trouvée ou vide.");
        }
        return count;
    }

    private void loadRecentInscriptions() {
        vboxInscriptions.getChildren().clear();
        boolean hasData = false;

        String sql = "SELECT a.nom, a.prenom, f.titre AS formation_titre, i.statut " +
                "FROM inscriptions i " +
                "JOIN apprenants a ON i.apprenant_id = a.id " +
                "JOIN sessions s ON i.session_id = s.id " +
                "JOIN formations f ON s.formation_id = f.id " +
                "ORDER BY i.id DESC LIMIT 5";

        try (Connection conn = Database.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                hasData = true;
                String fullName = rs.getString("nom") + " " + rs.getString("prenom");
                String formation = rs.getString("formation_titre");
                String statut = rs.getString("statut");
                vboxInscriptions.getChildren().add(createInscriptionItem(fullName, formation, statut));
            }
        } catch (Exception e) {
            System.err.println("Info: Impossible de charger les données récentes, utilisation de valeurs par défaut. ("
                    + e.getMessage() + ")");
        }

        // Fallback mockup items only if DB is empty/fails
        if (!hasData) {
            vboxInscriptions.getChildren()
                    .add(createInscriptionItem("Ahmed Mouline", "React.js & Node.js Fullstack", "Confirmée"));
            vboxInscriptions.getChildren()
                    .add(createInscriptionItem("Fatima Elhaddad", "React.js & Node.js Fullstack", "Confirmée"));
            vboxInscriptions.getChildren()
                    .add(createInscriptionItem("Rachid Zahidi", "Photoshop & Illustrator", "Confirmée"));
            vboxInscriptions.getChildren()
                    .add(createInscriptionItem("Salma Ouazzani", "Photoshop & Illustrator", "En attente"));
            vboxInscriptions.getChildren()
                    .add(createInscriptionItem("Mohamed Chraibi", "SEO & Google Ads", "Confirmée"));
        }
    }

    private HBox createInscriptionItem(String nomPrenom, String formation, String statut) {
        HBox hbox = new HBox();
        hbox.getStyleClass().addAll("list-item", "list-item-hover");
        hbox.setAlignment(Pos.CENTER_LEFT);

        VBox vbox = new VBox(5);
        Label lblNom = new Label(nomPrenom);
        lblNom.getStyleClass().add("list-item-name");
        Label lblFormation = new Label(formation);
        lblFormation.getStyleClass().add("list-item-subtitle");
        vbox.getChildren().addAll(lblNom, lblFormation);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblStatut = new Label(statut);
        if ("Confirmée".equalsIgnoreCase(statut) || "Confirme".equalsIgnoreCase(statut)
                || "Confirmé".equalsIgnoreCase(statut)) {
            lblStatut.setStyle(
                    "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-padding: 5 15 5 15; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
        } else {
            lblStatut.setStyle(
                    "-fx-background-color: #e2e8f0; -fx-text-fill: #475569; -fx-padding: 5 15 5 15; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 12px;");
        }

        hbox.getChildren().addAll(vbox, spacer, lblStatut);
        return hbox;
    }

    private void loadCharts() {
        // BarChart : Inscriptions par formation
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Inscriptions");

        String sqlBar = "SELECT f.titre, COUNT(i.id) AS total FROM inscriptions i " +
                "JOIN sessions s ON i.session_id = s.id " +
                "JOIN formations f ON s.formation_id = f.id " +
                "GROUP BY f.titre";

        try (Connection conn = Database.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sqlBar)) {
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("titre"), rs.getInt("total")));
            }
        } catch (Exception e) {
            System.err.println("Info: Erreur ou table inexistante pour BarChart: " + e.getMessage());
        }

        if (series.getData().isEmpty()) {
            series.getData().add(new XYChart.Data<>("Développement Web", 25));
            series.getData().add(new XYChart.Data<>("Java Spring", 18));
            series.getData().add(new XYChart.Data<>("React Native", 12));
            series.getData().add(new XYChart.Data<>("Design UI/UX", 30));
        }

        barChartInscriptions.getData().add(series);

        // PieChart : Statut des inscriptions
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        String sqlPie = "SELECT statut, COUNT(id) AS total FROM inscriptions GROUP BY statut";

        try (Connection conn = Database.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sqlPie)) {
            while (rs.next()) {
                String statut = rs.getString("statut");
                if (statut == null || statut.isEmpty())
                    statut = "En attente";
                pieChartData.add(new PieChart.Data(statut + " (" + rs.getInt("total") + ")", rs.getInt("total")));
            }
        } catch (Exception e) {
            System.err.println("Info: Erreur ou table inexistante pour PieChart: " + e.getMessage());
        }

        if (pieChartData.isEmpty()) {
            pieChartData.add(new PieChart.Data("Validé (45)", 45));
            pieChartData.add(new PieChart.Data("En attente (15)", 15));
            pieChartData.add(new PieChart.Data("Annulé (5)", 5));
        }

        pieChartStatut.setData(pieChartData);
    }
}
