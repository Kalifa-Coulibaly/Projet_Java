package com.gestion.formation.models;

public class Formation {
    private int id;
    private String titre;
    private String description;
    private int dureeHeures;
    private double prix;
    private int typeId;
    private String nomType; // champ virtuel pour affichage

    public Formation() {}

    public Formation(int id, String titre, String description, int dureeHeures, double prix, int typeId) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.dureeHeures = dureeHeures;
        this.prix = prix;
        this.typeId = typeId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDureeHeures() { return dureeHeures; }
    public void setDureeHeures(int dureeHeures) { this.dureeHeures = dureeHeures; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getTypeId() { return typeId; }
    public void setTypeId(int typeId) { this.typeId = typeId; }

    public String getNomType() { return nomType; }
    public void setNomType(String nomType) { this.nomType = nomType; }
}
