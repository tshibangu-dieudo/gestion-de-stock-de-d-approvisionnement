package com.example.examens.model;

import javafx.beans.property.*;

import java.time.LocalDate;

public class Commande {
    private final IntegerProperty id;
    private final StringProperty fournisseur;
    private final ObjectProperty<LocalDate> date;
    private final StringProperty description;

    public Commande(int id, String fournisseur, LocalDate date, String description) {
        this.id = new SimpleIntegerProperty(id);
        this.fournisseur = new SimpleStringProperty(fournisseur);
        this.date = new SimpleObjectProperty<>(date);
        this.description = new SimpleStringProperty(description);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getFournisseur() { return fournisseur.get(); }
    public StringProperty fournisseurProperty() { return fournisseur; }

    public LocalDate getDate() { return date.get(); }
    public ObjectProperty<LocalDate> dateProperty() { return date; }

    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }
}