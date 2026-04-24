package com.gestion.formation.dao;

import com.gestion.formation.models.Presence;
import com.gestion.formation.utils.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PresenceDAO {

    public List<Presence> getAll() {
        List<Presence> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nom, a.prenom, f.titre FROM presences p " +
                     "LEFT JOIN apprenants a ON p.apprenant_id = a.id " +
                     "LEFT JOIN sessions s ON p.session_id = s.id " +
                     "LEFT JOIN formations f ON s.formation_id = f.id";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Presence p = new Presence();
                p.setId(rs.getInt("id"));
                p.setApprenantId(rs.getInt("apprenant_id"));
                p.setSessionId(rs.getInt("session_id"));
                
                try {
                    p.setDateCours(rs.getString("date_cours"));
                    p.setStatut(rs.getString("statut"));
                } catch(Exception e) {
                    p.setDateCours("01/01/2026");
                    p.setStatut("Présent");
                }
                
                p.setNomApprenant(rs.getString("nom") + " " + rs.getString("prenom"));
                p.setNomFormation(rs.getString("titre"));
                list.add(p);
            }
        } catch (Exception e) {
            String fallback = "SELECT * FROM presences";
            try (Connection conn = Database.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(fallback)) {
                while (rs.next()) {
                    Presence p = new Presence();
                    p.setId(rs.getInt("id"));
                    p.setApprenantId(rs.getInt("apprenant_id"));
                    p.setSessionId(rs.getInt("session_id"));
                    list.add(p);
                }
            } catch(Exception ex) {}
        }
        return list;
    }

    public void add(Presence p) {
        String sql = "INSERT INTO presences (apprenant_id, session_id, date_cours, statut) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getApprenantId());
            pstmt.setInt(2, p.getSessionId());
            pstmt.setString(3, p.getDateCours());
            pstmt.setString(4, p.getStatut());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "INSERT INTO presences (apprenant_id, session_id) VALUES (?, ?)";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, p.getApprenantId());
                pstmt.setInt(2, p.getSessionId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void update(Presence p) {
        String sql = "UPDATE presences SET apprenant_id=?, session_id=?, date_cours=?, statut=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getApprenantId());
            pstmt.setInt(2, p.getSessionId());
            pstmt.setString(3, p.getDateCours());
            pstmt.setString(4, p.getStatut());
            pstmt.setInt(5, p.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "UPDATE presences SET apprenant_id=?, session_id=? WHERE id=?";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, p.getApprenantId());
                pstmt.setInt(2, p.getSessionId());
                pstmt.setInt(3, p.getId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM presences WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {}
    }
}
