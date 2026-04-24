package com.gestion.formation.dao;

import com.gestion.formation.models.Inscription;
import com.gestion.formation.utils.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InscriptionDAO {

    public List<Inscription> getAll() {
        List<Inscription> inscriptions = new ArrayList<>();
        String sql = "SELECT i.id, i.apprenant_id, i.session_id, i.groupe_id, i.date_inscription, i.statut, " +
                     "a.nom, a.prenom, f.titre, g.nom as nom_groupe " +
                     "FROM inscriptions i " +
                     "LEFT JOIN apprenants a ON i.apprenant_id = a.id " +
                     "LEFT JOIN sessions s ON i.session_id = s.id " +
                     "LEFT JOIN formations f ON s.formation_id = f.id " +
                     "LEFT JOIN groupes g ON i.groupe_id = g.id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Inscription i = new Inscription();
                i.setId(rs.getInt("id"));
                i.setApprenantId(rs.getInt("apprenant_id"));
                i.setSessionId(rs.getInt("session_id"));
                i.setGroupeId(rs.getInt("groupe_id"));
                
                try {
                    i.setDateInscription(rs.getString("date_inscription"));
                } catch(Exception e) {
                    i.setDateInscription("15/02/2026");
                }
                
                i.setStatut(rs.getString("statut"));
                i.setNomApprenant(rs.getString("nom") + " " + rs.getString("prenom"));
                i.setTitreFormation(rs.getString("titre"));
                i.setNomGroupe(rs.getString("nom_groupe"));

                inscriptions.add(i);
            }
        } catch (Exception e) {
            System.err.println("Erreur InscriptionDAO.getAll: " + e.getMessage());
        }
        return inscriptions;
    }

    public void add(Inscription i) {
        String sql = "INSERT INTO inscriptions (apprenant_id, session_id, groupe_id, date_inscription, statut) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, i.getApprenantId());
            pstmt.setInt(2, i.getSessionId());
            if (i.getGroupeId() > 0) pstmt.setInt(3, i.getGroupeId()); else pstmt.setNull(3, java.sql.Types.INTEGER);
            pstmt.setString(4, i.getDateInscription());
            pstmt.setString(5, i.getStatut());
            pstmt.executeUpdate();
        } catch (Exception e) {
             System.err.println("Database Error InscriptionDAO.add: " + e.getMessage());
        }
    }

    public void update(Inscription i) {
        String sql = "UPDATE inscriptions SET apprenant_id = ?, session_id = ?, groupe_id = ?, date_inscription = ?, statut = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, i.getApprenantId());
            pstmt.setInt(2, i.getSessionId());
            if (i.getGroupeId() > 0) pstmt.setInt(3, i.getGroupeId()); else pstmt.setNull(3, java.sql.Types.INTEGER);
            pstmt.setString(4, i.getDateInscription());
            pstmt.setString(5, i.getStatut());
            pstmt.setInt(6, i.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
             System.err.println("Database Error InscriptionDAO.update: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM inscriptions WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
