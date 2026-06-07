package com.example.lab15.classes;

import androidx.annotation.NonNull;

/**
 * Modèle Etudiant - Version "Premium" avec emojis et formatage propre.
 */
public class Etudiant {
    private int id;
    private String nom;
    private String prenom;

    public Etudiant() {}

    public Etudiant(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    public Etudiant(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    @NonNull
    @Override
    public String toString() {
        return String.format("🎓 [%02d] %s %s", id, nom.toUpperCase(), prenom);
    }
}
