package com.gestion.formation.dao;

import com.gestion.formation.models.Formateur;
import com.gestion.formation.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormateurDAO {

    public List<Formateur> getAll() {
        List<Formateur> formateurs = new ArrayList<>();
        String sql = "SELECT * FROM formateurs";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Formateur f = new Formateur(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("email"),
                    rs.getString("specialite"),
                    rs.getString("telephone")
                );
                formateurs.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return formateurs;
    }

    public void add(Formateur formateur) {
        String sql = "INSERT INTO formateurs (nom, prenom, email, specialite, telephone) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, formateur.getNom());
            pstmt.setString(2, formateur.getPrenom());
            pstmt.setString(3, formateur.getEmail());
            pstmt.setString(4, formateur.getSpecialite());
            pstmt.setString(5, formateur.getTelephone());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Formateur formateur) {
        String sql = "UPDATE formateurs SET nom=?, prenom=?, email=?, specialite=?, telephone=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, formateur.getNom());
            pstmt.setString(2, formateur.getPrenom());
            pstmt.setString(3, formateur.getEmail());
            pstmt.setString(4, formateur.getSpecialite());
            pstmt.setString(5, formateur.getTelephone());
            pstmt.setInt(6, formateur.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM formateurs WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
