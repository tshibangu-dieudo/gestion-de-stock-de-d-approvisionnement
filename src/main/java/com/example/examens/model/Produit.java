package com.example.examens.model;

import javafx.beans.property.*;

public class Produit {

    private final IntegerProperty id;
    private final StringProperty nom;
    private final StringProperty description;
    private final DoubleProperty prix;
    private final IntegerProperty quantite;
    private final IntegerProperty seuilAlerte;
    private final Categorie categorie;
    private final StringProperty codeBarre;

    public Produit(int id, String nom, String description, double prix, int quantite,
                   int seuilAlerte, Categorie categorie, String codeBarre) {
        this.id = new SimpleIntegerProperty(id);
        this.nom = new SimpleStringProperty(nom);
        this.description = new SimpleStringProperty(description);
        this.prix = new SimpleDoubleProperty(prix);
        this.quantite = new SimpleIntegerProperty(quantite);
        this.seuilAlerte = new SimpleIntegerProperty(seuilAlerte);
        this.categorie = categorie;
        this.codeBarre = new SimpleStringProperty(codeBarre);
    }

    // ===== Getters & Properties =====
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getNom() { return nom.get(); }
    public StringProperty nomProperty() { return nom; }

    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }

    public double getPrix() { return prix.get(); }
    public DoubleProperty prixProperty() { return prix; }

    public int getQuantite() { return quantite.get(); }
    public IntegerProperty quantiteProperty() { return quantite; }

    public int getSeuilAlerte() { return seuilAlerte.get(); }
    public IntegerProperty seuilAlerteProperty() { return seuilAlerte; }

    public Categorie getCategorie() { return categorie; }
    public String getCategorieNom() { return categorie.getNom(); }
    public StringProperty categorieNomProperty() { return new SimpleStringProperty(categorie.getNom()); }

    public String getCodeBarre() { return codeBarre.get(); }
    public StringProperty codeBarreProperty() { return codeBarre; }

    // ===== toString pour ComboBox =====
    @Override
    public String toString() {
        return nom.get(); // affichera le nom du produit dans le ComboBox
    }
}