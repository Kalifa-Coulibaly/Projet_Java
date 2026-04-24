package com.gestion.formation.models;

public class Presence {
    private int id;
    private int apprenantId;
    private int sessionId;
    private String dateCours;
    private String statut;
    
    // Virtual
    private String nomApprenant;
    private String nomFormation;

    public Presence() {}

    public Presence(int id, int apprenantId, int sessionId, String dateCours, String statut) {
        this.id = id;
        this.apprenantId = apprenantId;
        this.sessionId = sessionId;
        this.dateCours = dateCours;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getApprenantId() { return apprenantId; }
    public void setApprenantId(int apprenantId) { this.apprenantId = apprenantId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public String getDateCours() { return dateCours; }
    public void setDateCours(String dateCours) { this.dateCours = dateCours; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getNomApprenant() { return nomApprenant; }
    public void setNomApprenant(String nomApprenant) { this.nomApprenant = nomApprenant; }

    public String getNomFormation() { return nomFormation; }
    public void setNomFormation(String nomFormation) { this.nomFormation = nomFormation; }
}
