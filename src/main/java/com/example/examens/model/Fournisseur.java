package com.example.examens.model;

import javafx.beans.property.*;

public class Fournisseur {

    private final IntegerProperty id;
    private final StringProperty nom;
    private final StringProperty telephone;
    private final StringProperty email;
    private final StringProperty adresse;

    public Fournisseur(int id, String nom, String telephone, String email, String adresse) {
        this.id = new SimpleIntegerProperty(id);
        this.nom = new SimpleStringProperty(nom);
        this.telephone = new SimpleStringProperty(telephone);
        this.email = new SimpleStringProperty(email);
        this.adresse = new SimpleStringProperty(adresse);
    }

    // ===== Getters & Properties =====
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getNom() { return nom.get(); }
    public StringProperty nomProperty() { return nom; }

    public String getTelephone() { return telephone.get(); }
    public StringProperty telephoneProperty() { return telephone; }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }

    public String getAdresse() { return adresse.get(); }
    public StringProperty adresseProperty() { return adresse; }

    // ===== toString pour ComboBox =====
    @Override
    public String toString() {
        return nom.get(); // affichera le nom du fournisseur dans le ComboBox
    }
}