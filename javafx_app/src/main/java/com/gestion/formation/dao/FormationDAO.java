package com.gestion.formation.dao;

import com.gestion.formation.models.Formation;
import com.gestion.formation.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormationDAO {

    public List<Formation> getAll() {
        List<Formation> formations = new ArrayList<>();
        String sql = "SELECT f.*, t.nom AS type_nom FROM formations f " +
                     "LEFT JOIN types_formations t ON f.type_id = t.id " +
                     "ORDER BY f.titre ASC";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Formation f = new Formation(
                    rs.getInt("id"),
                    rs.getString("titre"),
                    rs.getString("description"),
                    rs.getInt("duree_heures"),
                    rs.getDouble("prix"),
                    rs.getInt("type_id")
                );
                f.setNomType(rs.getString("type_nom") != null ? rs.getString("type_nom") : "—");
                formations.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return formations;
    }

    public void add(Formation formation) {
        String sql = "INSERT INTO formations (titre, description, duree_heures, prix, type_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, formation.getTitre());
            pstmt.setString(2, formation.getDescription());
            pstmt.setInt(3, formation.getDureeHeures());
            pstmt.setDouble(4, formation.getPrix());
            if (formation.getTypeId() != 0) {
                pstmt.setInt(5, formation.getTypeId());
            } else {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            }

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Formation formation) {
        String sql = "UPDATE formations SET titre=?, description=?, duree_heures=?, prix=?, type_id=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, formation.getTitre());
            pstmt.setString(2, formation.getDescription());
            pstmt.setInt(3, formation.getDureeHeures());
            pstmt.setDouble(4, formation.getPrix());
            if (formation.getTypeId() != 0) {
                pstmt.setInt(5, formation.getTypeId());
            } else {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            }
            pstmt.setInt(6, formation.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM formations WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
