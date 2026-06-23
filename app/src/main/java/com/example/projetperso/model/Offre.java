package com.example.projetperso.model;

import com.google.gson.annotations.SerializedName;

public class Offre {
    private int id;

    @SerializedName("Contrat") // Le JSON a un 'C' majuscule
    private String contrat;

    @SerializedName("titre")
    private String titre;

    @SerializedName("description")
    private String description;

    @SerializedName("date")
    private String date;

    @SerializedName("info")
    private String info;

    // Dans ton JSON c'est "Recruteur" avec un R majuscule
    @SerializedName("Entreprise")
    private String entreprise_id;

    // --- GETTERS ---
    public int getId() { return id; }
    public String getContrat() { return contrat; } // J'ai renommé getName en getContrat pour plus de clarté
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getInfo() { return info; }
    public String getEntreprise() { return entreprise_id; }
}