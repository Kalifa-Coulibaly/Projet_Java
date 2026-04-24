package com.gestion.formation.models;

public class Paiement {
    private int id;
    private int inscriptionId;
    private double montant;
    private String datePaiement;
    private String methode;
    
    // Virtual
    private String nomApprenant;
    private String titreFormation;

    public Paiement() {}

    public Paiement(int id, int inscriptionId, double montant, String datePaiement, String methode) {
        this.id = id;
        this.inscriptionId = inscriptionId;
        this.montant = montant;
        this.datePaiement = datePaiement;
        this.methode = methode;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getInscriptionId() { return inscriptionId; }
    public void setInscriptionId(int inscriptionId) { this.inscriptionId = inscriptionId; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public String getDatePaiement() { return datePaiement; }
    public void setDatePaiement(String datePaiement) { this.datePaiement = datePaiement; }

    public String getMethode() { return methode; }
    public void setMethode(String methode) { this.methode = methode; }

    public String getNomApprenant() { return nomApprenant; }
    public void setNomApprenant(String nomApprenant) { this.nomApprenant = nomApprenant; }

    public String getTitreFormation() { return titreFormation; }
    public void setTitreFormation(String titreFormation) { this.titreFormation = titreFormation; }
}
