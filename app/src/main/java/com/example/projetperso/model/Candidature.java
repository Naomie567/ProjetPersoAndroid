package com.example.projetperso.model;

import com.google.gson.annotations.SerializedName;
import java.util.Date;

public class Candidature {

    private int id;
    private String message;
    private String cv;

    @SerializedName("date_postulation")
    private Date date_postulation; // On garde pour l'affichage uniquement

    private String etat;

    // Vérifie bien que le nom correspond à ce que Symfony attend (ex: "id_offre" ou "offre")
    @SerializedName("id_offre")
    private String idOffre;
    @SerializedName("user")
    private String user;
    public Candidature() {
    }

    /**
     * Constructeur
     */
    public Candidature(String message, String cv, String idOffre ,String user) {
        this.message = message;
        this.cv = cv;
        this.idOffre = idOffre;
        this.user = user;
    }

    // --- GETTERS ---
    public int getId() { return id; }
    public String getMessage() { return message; }
    public String getCv() { return cv; }
    public Date getDate_postulation() { return date_postulation; }
    public String getEtat() { return etat; }
    public String getIdOffre() { return idOffre; }
    public String getUser() { return user; }

    // --- SETTERS ---
    public void setId(int id) { this.id = id; }
    public void setMessage(String message) { this.message = message; }
    public void setCv(String cv) { this.cv = cv; }
    public void setDate_postulation(Date date_postulation) { this.date_postulation = date_postulation; }
    public void setEtat(String etat) { this.etat = etat; }
    public void setIdOffre(String idOffre) { this.idOffre = idOffre; }
    public void setUser(String user) { this.user = user; }
}