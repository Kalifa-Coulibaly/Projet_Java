package com.gestion.formation.controllers;

import com.gestion.formation.dao.SeanceDAO;
import com.gestion.formation.models.Seance;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class PlanningController implements Initializable {

    @FXML private HBox weekContainer;

    private SeanceDAO seanceDAO = new SeanceDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadData();
    }

    @FXML
    public void loadData() {
        weekContainer.getChildren().clear();
        
        List<Seance> allSeances = seanceDAO.getAll();
        
        // Grouper les séances par date
        Map<String, List<Seance>> mapByDate = allSeances.stream()
            .collect(Collectors.groupingBy(s -> s.getDateSeance() != null ? s.getDateSeance() : "Inconnue"));

        // Pour la démonstration, on génère 6 colonnes (Lundi au Samedi) à partir de la date d'aujourd'hui
        LocalDate today = LocalDate.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter displayFormat = DateTimeFormatter.ofPattern("EE dd MMM");

        for (int i = 0; i < 6; i++) {
            LocalDate day = today.plusDays(i);
            String strDate = day.format(dtf);
            String displayDate = day.format(displayFormat);

            VBox dayCol = new VBox(12);
            dayCol.setPrefWidth(240);
            dayCol.setMinWidth(240);
            HBox.setHgrow(dayCol, Priority.ALWAYS);

            // Titre du jour
            Label lblDay = new Label(displayDate);
            lblDay.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e293b;");
            
            VBox cardsBox = new VBox(12);
            cardsBox.setAlignment(Pos.TOP_CENTER);
            
            List<Seance> seancesDuJour = mapByDate.get(strDate);
            if (seancesDuJour != null && !seancesDuJour.isEmpty()) {
                for (Seance s : seancesDuJour) {
                    cardsBox.getChildren().add(createPlanningCard(s));
                }
            } else {
                Label lblVide = new Label("Aucun cours");
                lblVide.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic;");
                cardsBox.getChildren().add(lblVide);
            }

            dayCol.getChildren().addAll(lblDay, cardsBox);
            weekContainer.getChildren().add(dayCol);
        }
    }

    private VBox createPlanningCard(Seance s) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2); -fx-border-color: #e2e8f0; -fx-border-radius: 12;");
        
        Label lblTime = new Label("⏰ " + s.getHeureDebut() + " - " + s.getHeureFin());
        lblTime.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #3b82f6;");
        
        Label lblForm = new Label(s.getNomFormation() != null ? s.getNomFormation() : "Formation");
        lblForm.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        lblForm.setWrapText(true);
        
        String grp = (s.getNomGroupe() != null && !s.getNomGroupe().isEmpty()) ? s.getNomGroupe() : "Groupe général";
        Label lblGroupe = new Label("👥 " + grp);
        lblGroupe.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        card.getChildren().addAll(lblTime, lblForm, lblGroupe);
        return card;
    }
}
