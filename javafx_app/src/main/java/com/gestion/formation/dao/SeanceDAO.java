package com.gestion.formation.dao;

import com.gestion.formation.models.Seance;
import com.gestion.formation.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeanceDAO {

    public List<Seance> getAll() {
        List<Seance> list = new ArrayList<>();
        String sql = "SELECT s.*, f.titre as formation_titre, g.nom as nom_groupe " +
                     "FROM seances s " +
                     "JOIN sessions sess ON s.session_id = sess.id " +
                     "JOIN formations f ON sess.formation_id = f.id " +
                     "LEFT JOIN groupes g ON s.groupe_id = g.id " +
                     "ORDER BY s.date_seance DESC";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Seance seance = new Seance(
                    rs.getInt("id"),
                    rs.getInt("session_id"),
                    rs.getInt("groupe_id"),
                    rs.getString("date_seance"),
                    rs.getString("heure_debut"),
                    rs.getString("heure_fin")
                );
                seance.setNomFormation(rs.getString("formation_titre"));
                seance.setNomGroupe(rs.getString("nom_groupe"));
                list.add(seance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void add(Seance s) {
        String sql = "INSERT INTO seances (session_id, groupe_id, date_seance, heure_debut, heure_fin) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, s.getSessionId());
            if (s.getGroupeId() > 0) pstmt.setInt(2, s.getGroupeId()); else pstmt.setNull(2, Types.INTEGER);
            pstmt.setString(3, s.getDateSeance());
            pstmt.setString(4, s.getHeureDebut());
            pstmt.setString(5, s.getHeureFin());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Seance s) {
        String sql = "UPDATE seances SET session_id = ?, groupe_id = ?, date_seance = ?, heure_debut = ?, heure_fin = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, s.getSessionId());
            if (s.getGroupeId() > 0) pstmt.setInt(2, s.getGroupeId()); else pstmt.setNull(2, Types.INTEGER);
            pstmt.setString(3, s.getDateSeance());
            pstmt.setString(4, s.getHeureDebut());
            pstmt.setString(5, s.getHeureFin());
            pstmt.setInt(6, s.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM seances WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
