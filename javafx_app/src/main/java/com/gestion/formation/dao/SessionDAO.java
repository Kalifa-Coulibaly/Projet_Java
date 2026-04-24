package com.gestion.formation.dao;

import com.gestion.formation.models.Session;
import com.gestion.formation.utils.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SessionDAO {

    public List<Session> getAll() {
        List<Session> list = new ArrayList<>();
        String sql = "SELECT s.*, f.titre, sa.nom FROM sessions s LEFT JOIN formations f ON s.formation_id = f.id LEFT JOIN salles sa ON s.salle_id = sa.id";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Session s = new Session();
                s.setId(rs.getInt("id"));
                s.setFormationId(rs.getInt("formation_id"));
                s.setSalleId(rs.getInt("salle_id"));
                
                try {
                    s.setDateDebut(rs.getString("date_debut"));
                    s.setDateFin(rs.getString("date_fin"));
                    s.setStatut(rs.getString("statut"));
                } catch(Exception e) {
                    s.setDateDebut("Non définie");
                    s.setDateFin("Non définie");
                    s.setStatut("En cours");
                }
                
                s.setNomFormation(rs.getString("titre"));
                s.setNomSalle(rs.getString("nom"));
                list.add(s);
            }
        } catch (Exception e) {
            String fallbackSql = "SELECT * FROM sessions";
            try (Connection conn = Database.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(fallbackSql)) {
                while (rs.next()) {
                    Session s = new Session();
                    s.setId(rs.getInt("id"));
                    s.setFormationId(rs.getInt("formation_id"));
                    s.setSalleId(rs.getInt("salle_id"));
                    list.add(s);
                }
            } catch(Exception ex) {}
        }
        return list;
    }

    public void add(Session s) {
        String sql = "INSERT INTO sessions (formation_id, salle_id, date_debut, date_fin, statut) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, s.getFormationId());
            pstmt.setInt(2, s.getSalleId());
            pstmt.setString(3, s.getDateDebut());
            pstmt.setString(4, s.getDateFin());
            pstmt.setString(5, s.getStatut());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "INSERT INTO sessions (formation_id, salle_id) VALUES (?, ?)";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, s.getFormationId());
                pstmt.setInt(2, s.getSalleId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void update(Session s) {
        String sql = "UPDATE sessions SET formation_id=?, salle_id=?, date_debut=?, date_fin=?, statut=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, s.getFormationId());
            pstmt.setInt(2, s.getSalleId());
            pstmt.setString(3, s.getDateDebut());
            pstmt.setString(4, s.getDateFin());
            pstmt.setString(5, s.getStatut());
            pstmt.setInt(6, s.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "UPDATE sessions SET formation_id=?, salle_id=? WHERE id=?";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, s.getFormationId());
                pstmt.setInt(2, s.getSalleId());
                pstmt.setInt(3, s.getId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM sessions WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {}
    }
}
