package com.gestion.formation.dao;

import com.gestion.formation.models.Paiement;
import com.gestion.formation.utils.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PaiementDAO {

    public List<Paiement> getAll() {
        List<Paiement> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nom, a.prenom, f.titre FROM paiements p " +
                     "LEFT JOIN inscriptions i ON p.inscription_id = i.id " +
                     "LEFT JOIN apprenants a ON i.apprenant_id = a.id " +
                     "LEFT JOIN sessions s ON i.session_id = s.id " +
                     "LEFT JOIN formations f ON s.formation_id = f.id";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Paiement p = new Paiement();
                p.setId(rs.getInt("id"));
                p.setInscriptionId(rs.getInt("inscription_id"));
                p.setMontant(rs.getDouble("montant"));
                
                try {
                    p.setDatePaiement(rs.getString("date_paiement"));
                    p.setMethode(rs.getString("methode"));
                } catch(Exception e) {
                    p.setDatePaiement("01/01/2026");
                    p.setMethode("Non définie");
                }
                
                p.setNomApprenant(rs.getString("nom") + " " + rs.getString("prenom"));
                p.setTitreFormation(rs.getString("titre"));
                list.add(p);
            }
        } catch (Exception e) {
            String fallback = "SELECT * FROM paiements";
            try (Connection conn = Database.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(fallback)) {
                while (rs.next()) {
                    Paiement p = new Paiement();
                    p.setId(rs.getInt("id"));
                    p.setInscriptionId(rs.getInt("inscription_id"));
                    p.setMontant(rs.getDouble("montant"));
                    list.add(p);
                }
            } catch(Exception ex) {}
        }
        return list;
    }

    public void add(Paiement p) {
        String sql = "INSERT INTO paiements (inscription_id, montant, date_paiement, methode) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getInscriptionId());
            pstmt.setDouble(2, p.getMontant());
            pstmt.setString(3, p.getDatePaiement());
            pstmt.setString(4, p.getMethode());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "INSERT INTO paiements (inscription_id, montant) VALUES (?, ?)";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, p.getInscriptionId());
                pstmt.setDouble(2, p.getMontant());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void update(Paiement p) {
        String sql = "UPDATE paiements SET inscription_id=?, montant=?, date_paiement=?, methode=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getInscriptionId());
            pstmt.setDouble(2, p.getMontant());
            pstmt.setString(3, p.getDatePaiement());
            pstmt.setString(4, p.getMethode());
            pstmt.setInt(5, p.getId());
            pstmt.executeUpdate();
        } catch (Exception e) {
             String sql2 = "UPDATE paiements SET inscription_id=?, montant=? WHERE id=?";
             try (Connection conn = Database.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql2)) {
                pstmt.setInt(1, p.getInscriptionId());
                pstmt.setDouble(2, p.getMontant());
                pstmt.setInt(3, p.getId());
                pstmt.executeUpdate();
             } catch(Exception ex) {}
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM paiements WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {}
    }
}
