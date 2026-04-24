package com.gestion.formation.models;

public class Groupe {
    private int id;
    private String nom;
    private int sessionId;

    public Groupe(int id, String nom, int sessionId) {
        this.id = id;
        this.nom = nom;
        this.sessionId = sessionId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    @Override
    public String toString() {
        return nom;
    }
}
