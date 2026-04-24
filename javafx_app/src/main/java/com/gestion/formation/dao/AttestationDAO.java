package com.gestion.formation.dao;

import com.gestion.formation.models.Attestation;
import com.gestion.formation.utils.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AttestationDAO {

    public List<Attestation> getAll() {
        List<Attestation> list = new ArrayList<>();
        String sql = "SELECT a.*, ap.nom, ap.prenom, f.titre FROM attestations a " +
                     "LEFT JOIN apprenants ap ON a.apprenant_id = ap.id " +
                     "LEFT JOIN formations f ON a.formation_id = f.id";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Attestation a = new Attestation();
                a.setId(rs.getInt("id"));
                a.setApprenantId(rs.getInt("apprenant_id"));
                a.setFormationId(rs.getInt("formation_id"));
                
                try {
                    a.setDateEmission(rs.getString("date_emission"));
                    a.setStatut(rs.getString("statut"));
                } catch(Exception e) {
                    a.setDateEmission("01/01/2026");
                    a.setStatut("Délivrée");
                }
                
                a.setNomApprenant(rs.getString("nom") + " " + rs.getString("prenom"));
                a.setTitreFormation(rs.getString("titre"));
                list.add(a);
            }
        } catch (Exception e) {
            String fallback = "SELECT * FROM attestations";
            try (Connection conn = Database.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(fallback)) {
                while (rs.next()) {
                    Attestation a = new Attestation();
                    a.setId(rs.getInt("id"));
                    a.setApprenantId(rs.getInt("apprenant_id"));
                    a.setFormationId(rs.getInt("formation_id"));
                    list.add(a);
                }
            } catch(Exception ex) {}
        }
        return list;
    }

    public void add(Attestation a) {
        String sql = "INSERT INTO attestations (apprenant_id, formation_id, date_emission, statut) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, a.getApprenantId());
            pstmt.setInt(2, a.getFormationId());
            pstmt.setString(3, a.getDateEmission());
            pstmt.setString(4, a.getStatut());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "INSERT INTO attestations (apprenant_id, formation_id) VALUES (?, ?)";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, a.getApprenantId());
                pstmt.setInt(2, a.getFormationId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void update(Attestation a) {
        String sql = "UPDATE attestations SET apprenant_id=?, formation_id=?, date_emission=?, statut=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, a.getApprenantId());
            pstmt.setInt(2, a.getFormationId());
            pstmt.setString(3, a.getDateEmission());
            pstmt.setString(4, a.getStatut());
            pstmt.setInt(5, a.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "UPDATE attestations SET apprenant_id=?, formation_id=? WHERE id=?";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, a.getApprenantId());
                pstmt.setInt(2, a.getFormationId());
                pstmt.setInt(3, a.getId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM attestations WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {}
    }
}
