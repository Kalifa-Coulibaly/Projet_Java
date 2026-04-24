package com.gestion.formation.models;

public class Attestation {
    private int id;
    private int apprenantId;
    private int formationId;
    private String dateEmission;
    private String statut;
    
    // Virtual
    private String nomApprenant;
    private String titreFormation;

    public Attestation() {}

    public Attestation(int id, int apprenantId, int formationId, String dateEmission, String statut) {
        this.id = id;
        this.apprenantId = apprenantId;
        this.formationId = formationId;
        this.dateEmission = dateEmission;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getApprenantId() { return apprenantId; }
    public void setApprenantId(int apprenantId) { this.apprenantId = apprenantId; }

    public int getFormationId() { return formationId; }
    public void setFormationId(int formationId) { this.formationId = formationId; }

    public String getDateEmission() { return dateEmission; }
    public void setDateEmission(String dateEmission) { this.dateEmission = dateEmission; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getNomApprenant() { return nomApprenant; }
    public void setNomApprenant(String nomApprenant) { this.nomApprenant = nomApprenant; }

    public String getTitreFormation() { return titreFormation; }
    public void setTitreFormation(String titreFormation) { this.titreFormation = titreFormation; }
}
