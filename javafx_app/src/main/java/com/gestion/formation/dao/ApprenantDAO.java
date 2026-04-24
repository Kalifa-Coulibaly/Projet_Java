package com.gestion.formation.dao;

import com.gestion.formation.models.Apprenant;
import com.gestion.formation.utils.Database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ApprenantDAO {

    public List<Apprenant> getAll() {
        List<Apprenant> apprenants = new ArrayList<>();
        String sql = "SELECT * FROM apprenants";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Apprenant apprenant = mapResultSetToApprenant(rs);
                apprenants.add(apprenant);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return apprenants;
    }

    public void add(Apprenant apprenant) {
        String sql = "INSERT INTO apprenants (cin, nom, prenom, date_naissance, email, telephone, adresse) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, apprenant.getCin());
            pstmt.setString(2, apprenant.getNom());
            pstmt.setString(3, apprenant.getPrenom());
            if (apprenant.getDateNaissance() != null) {
                pstmt.setDate(4, Date.valueOf(apprenant.getDateNaissance()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            pstmt.setString(5, apprenant.getEmail());
            pstmt.setString(6, apprenant.getTelephone());
            pstmt.setString(7, apprenant.getAdresse());
            
            pstmt.executeUpdate();
            System.out.println("Apprenant ajouté avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void update(Apprenant apprenant) {
        String sql = "UPDATE apprenants SET cin=?, nom=?, prenom=?, date_naissance=?, email=?, telephone=?, adresse=? WHERE id=?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, apprenant.getCin());
            pstmt.setString(2, apprenant.getNom());
            pstmt.setString(3, apprenant.getPrenom());
            if (apprenant.getDateNaissance() != null) {
                pstmt.setDate(4, Date.valueOf(apprenant.getDateNaissance()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            pstmt.setString(5, apprenant.getEmail());
            pstmt.setString(6, apprenant.getTelephone());
            pstmt.setString(7, apprenant.getAdresse());
            pstmt.setInt(8, apprenant.getId());
            
            pstmt.executeUpdate();
            System.out.println("Apprenant mis à jour.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM apprenants WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Apprenant supprimé.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Apprenant mapResultSetToApprenant(ResultSet rs) throws SQLException {
        Apprenant apprenant = new Apprenant();
        apprenant.setId(rs.getInt("id"));
        apprenant.setCin(rs.getString("cin"));
        apprenant.setNom(rs.getString("nom"));
        apprenant.setPrenom(rs.getString("prenom"));
        
        Date dbDate = rs.getDate("date_naissance");
        if (dbDate != null) {
            apprenant.setDateNaissance(dbDate.toLocalDate());
        }
        
        apprenant.setEmail(rs.getString("email"));
        apprenant.setTelephone(rs.getString("telephone"));
        apprenant.setAdresse(rs.getString("adresse"));
        
        return apprenant;
    }
}
