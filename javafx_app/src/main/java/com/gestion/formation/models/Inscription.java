package com.gestion.formation.models;

public class Inscription {
    private int id;
    private int apprenantId;
    private int sessionId;
    private int groupeId;
    private String dateInscription;
    private String statut;
    
    // Virtual fields for display
    private String nomApprenant;
    private String titreFormation;
    private String nomGroupe;

    public Inscription() {
    }

    public Inscription(int id, int apprenantId, int sessionId, int groupeId, String dateInscription, String statut) {
        this.id = id;
        this.apprenantId = apprenantId;
        this.sessionId = sessionId;
        this.groupeId = groupeId;
        this.dateInscription = dateInscription;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getApprenantId() { return apprenantId; }
    public void setApprenantId(int apprenantId) { this.apprenantId = apprenantId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public String getDateInscription() { return dateInscription; }
    public void setDateInscription(String dateInscription) { this.dateInscription = dateInscription; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getNomApprenant() { return nomApprenant; }
    public void setNomApprenant(String nomApprenant) { this.nomApprenant = nomApprenant; }

    public String getTitreFormation() { return titreFormation; }
    public void setTitreFormation(String titreFormation) { this.titreFormation = titreFormation; }

    public int getGroupeId() { return groupeId; }
    public void setGroupeId(int groupeId) { this.groupeId = groupeId; }

    public String getNomGroupe() { return nomGroupe; }
    public void setNomGroupe(String nomGroupe) { this.nomGroupe = nomGroupe; }
}
