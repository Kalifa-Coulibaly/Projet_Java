package com.gestion.formation.dao;

import com.gestion.formation.models.Salle;
import com.gestion.formation.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalleDAO {

    public List<Salle> getAll() {
        List<Salle> salles = new ArrayList<>();
        String sql = "SELECT * FROM salles";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Salle s = new Salle(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getInt("capacite")
                );
                salles.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salles;
    }

    public void add(Salle salle) {
        String sql = "INSERT INTO salles (nom, capacite) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, salle.getNom());
            pstmt.setInt(2, salle.getCapacite());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Salle salle) {
        String sql = "UPDATE salles SET nom=?, capacite=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, salle.getNom());
            pstmt.setInt(2, salle.getCapacite());
            pstmt.setInt(3, salle.getId());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM salles WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
