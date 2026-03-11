package com.example.examens.model;

import javafx.beans.property.*;

public class LigneCommande {

    private final ObjectProperty<Produit> produit = new SimpleObjectProperty<>();
    private final IntegerProperty quantite = new SimpleIntegerProperty();
    private final DoubleProperty prix = new SimpleDoubleProperty();

    public LigneCommande(Produit produit, int quantite, double prix) {
        this.produit.set(produit);
        this.quantite.set(quantite);
        this.prix.set(prix);
    }

    public Produit getProduit() { return produit.get(); }
    public ObjectProperty<Produit> produitProperty() { return produit; }

    public int getQuantite() { return quantite.get(); }
    public IntegerProperty quantiteProperty() { return quantite; }

    public double getPrix() { return prix.get(); }
    public DoubleProperty prixProperty() { return prix; }
}