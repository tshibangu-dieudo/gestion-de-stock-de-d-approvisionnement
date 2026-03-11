package com.example.examens.model;

import javafx.beans.property.*;

public class Categorie {

    private IntegerProperty id;
    private StringProperty nom;
    private StringProperty description;

    public Categorie(int id, String nom, String description) {
        this.id = new SimpleIntegerProperty(id);
        this.nom = new SimpleStringProperty(nom);
        this.description = new SimpleStringProperty(description);
    }

    // Getters & setters
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getNom() { return nom.get(); }
    public StringProperty nomProperty() { return nom; }
    public void setNom(String nom) { this.nom.set(nom); }

    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }
    public void setDescription(String description) { this.description.set(description); }

    // 🔥 IMPORTANT POUR LE COMBOBOX
    @Override
    public String toString() {
        return getNom();
    }
}