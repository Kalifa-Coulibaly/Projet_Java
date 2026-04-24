module com.gestion.formation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires itextpdf;

    opens com.gestion.formation to javafx.fxml;
    opens com.gestion.formation.controllers to javafx.fxml;
    opens com.gestion.formation.models to javafx.base; // Pour les TableView

    exports com.gestion.formation;
    exports com.gestion.formation.controllers;
    exports com.gestion.formation.models;
    exports com.gestion.formation.dao;
}
