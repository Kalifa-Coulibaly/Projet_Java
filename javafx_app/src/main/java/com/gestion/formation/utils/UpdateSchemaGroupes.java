package com.gestion.formation.utils;

import java.sql.Connection;
import java.sql.Statement;

public class UpdateSchemaGroupes {
    public static void main(String[] args) {
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create groupes table
            String createGroupes = "CREATE TABLE IF NOT EXISTS groupes (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nom VARCHAR(100) NOT NULL, " +
                "session_id INT NOT NULL, " +
                "FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE" +
            ")";
            stmt.executeUpdate(createGroupes);

            // Alter inscriptions table
            try {
                stmt.executeUpdate("ALTER TABLE inscriptions ADD COLUMN groupe_id INT");
                stmt.executeUpdate("ALTER TABLE inscriptions ADD FOREIGN KEY (groupe_id) REFERENCES groupes(id) ON DELETE SET NULL");
            } catch (Exception e) {
                System.out.println("Column groupe_id might already exist in inscriptions: " + e.getMessage());
            }

            // Alter seances table
            try {
                stmt.executeUpdate("ALTER TABLE seances ADD COLUMN groupe_id INT");
                stmt.executeUpdate("ALTER TABLE seances ADD FOREIGN KEY (groupe_id) REFERENCES groupes(id) ON DELETE SET NULL");
            } catch (Exception e) {
                System.out.println("Column groupe_id might already exist in seances: " + e.getMessage());
            }
            
            System.out.println("Mise à jour du schéma terminée avec succès.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
