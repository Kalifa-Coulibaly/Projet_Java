package com.gestion.formation.utils;

import java.sql.Connection;
import java.sql.Statement;

public class UpdateSchema {
    public static void main(String[] args) {
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Drop de la table presences...");
            stmt.execute("DROP TABLE IF EXISTS presences");
            
            System.out.println("Création de la table presences avec la bonne structure...");
            stmt.execute("CREATE TABLE presences (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "apprenant_id INT," +
                "session_id INT," +
                "date_cours VARCHAR(20)," +
                "statut VARCHAR(20)" +
                ")");
                
            System.out.println("Succès ! La table est prête.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
