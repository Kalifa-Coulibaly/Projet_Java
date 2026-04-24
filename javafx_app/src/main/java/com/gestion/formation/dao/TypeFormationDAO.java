package com.gestion.formation.dao;

import com.gestion.formation.models.TypeFormation;
import com.gestion.formation.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TypeFormationDAO {

    public List<TypeFormation> getAll() {
        List<TypeFormation> list = new ArrayList<>();
        String sql = "SELECT * FROM types_formations ORDER BY nom ASC";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new TypeFormation(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void add(TypeFormation tf) {
        String sql = "INSERT INTO types_formations (nom, description) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tf.getNom());
            pstmt.setString(2, tf.getDescription());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(TypeFormation tf) {
        String sql = "UPDATE types_formations SET nom = ?, description = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tf.getNom());
            pstmt.setString(2, tf.getDescription());
            pstmt.setInt(3, tf.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM types_formations WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
