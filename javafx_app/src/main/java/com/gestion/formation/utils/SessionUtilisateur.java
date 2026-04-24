package com.gestion.formation.utils;

import com.gestion.formation.models.Utilisateur;

/**
 * Singleton pour stocker la session de l'utilisateur connecté.
 * Accessible depuis n'importe quel contrôleur.
 */
public class SessionUtilisateur {
    private static SessionUtilisateur instance;
    private Utilisateur utilisateur;

    private SessionUtilisateur() {}

    public static SessionUtilisateur getInstance() {
        if (instance == null) {
            instance = new SessionUtilisateur();
        }
        return instance;
    }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public String getRole() {
        return utilisateur != null ? utilisateur.getRole() : "";
    }

    public boolean isAdmin() {
        String role = getRole().toLowerCase();
        return role.equals("admin");
    }

    public boolean isResponsable() {
        String role = getRole().toLowerCase();
        return role.equals("responsable") || role.equals("admin");
    }

    public boolean isFormateur() {
        String role = getRole().toLowerCase();
        return role.equals("formateur");
    }

    public void clear() {
        utilisateur = null;
    }
}
