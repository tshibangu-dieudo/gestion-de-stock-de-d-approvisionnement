package com.example.examens.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Historique {
    private final IntegerProperty id;
    private final StringProperty produitNom;
    private final StringProperty type;
    private final IntegerProperty quantite;
    private final ObjectProperty<LocalDate> date;

    public Historique(int id, String produitNom, String type, int quantite, LocalDate date) {
        this.id = new SimpleIntegerProperty(id);
        this.produitNom = new SimpleStringProperty(produitNom);
        this.type = new SimpleStringProperty(type);
        this.quantite = new SimpleIntegerProperty(quantite);
        this.date = new SimpleObjectProperty<>(date);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getProduitNom() { return produitNom.get(); }
    public StringProperty produitNomProperty() { return produitNom; }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }

    public int getQuantite() { return quantite.get(); }
    public IntegerProperty quantiteProperty() { return quantite; }

    public LocalDate getDate() { return date.get(); }
    public ObjectProperty<LocalDate> dateProperty() { return date; }
}
