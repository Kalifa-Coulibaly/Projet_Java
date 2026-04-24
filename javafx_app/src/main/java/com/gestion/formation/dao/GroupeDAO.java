package com.gestion.formation.dao;

import com.gestion.formation.models.Groupe;
import com.gestion.formation.utils.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GroupeDAO {
    public List<Groupe> getAllBySession(int sessionId) {
        List<Groupe> groupes = new ArrayList<>();
        String sql = "SELECT * FROM groupes WHERE session_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                groupes.add(new Groupe(rs.getInt("id"), rs.getString("nom"), rs.getInt("session_id")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groupes;
    }

    public List<Groupe> getAll() {
        List<Groupe> groupes = new ArrayList<>();
        String sql = "SELECT * FROM groupes";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                groupes.add(new Groupe(rs.getInt("id"), rs.getString("nom"), rs.getInt("session_id")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groupes;
    }

    public Groupe getById(int id) {
        String sql = "SELECT * FROM groupes WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Groupe(rs.getInt("id"), rs.getString("nom"), rs.getInt("session_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void add(Groupe groupe) {
        String sql = "INSERT INTO groupes (nom, session_id) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, groupe.getNom());
            stmt.setInt(2, groupe.getSessionId());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                groupe.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Groupe groupe) {
        String sql = "UPDATE groupes SET nom = ?, session_id = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, groupe.getNom());
            stmt.setInt(2, groupe.getSessionId());
            stmt.setInt(3, groupe.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM groupes WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
