package com.example.examens.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class MouvementMagasinier {

    private IntegerProperty id;
    private IntegerProperty produitId;
    private StringProperty produitNom;
    private StringProperty type;
    private IntegerProperty quantite;
    private ObjectProperty<LocalDateTime> dateMouvement;
    private StringProperty reference;

    public MouvementMagasinier(int id, int produitId, String produitNom, String type, int quantite,
                     LocalDateTime dateMouvement, String reference) {

        this.id = new SimpleIntegerProperty(id);
        this.produitId = new SimpleIntegerProperty(produitId);
        this.produitNom = new SimpleStringProperty(produitNom);
        this.type = new SimpleStringProperty(type);
        this.quantite = new SimpleIntegerProperty(quantite);
        this.dateMouvement = new SimpleObjectProperty<>(dateMouvement);
        this.reference = new SimpleStringProperty(reference);
    }

    // ===== ID =====
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    // ===== Produit ID =====
    public int getProduitId() { return produitId.get(); }
    public IntegerProperty produitIdProperty() { return produitId; }

    // ===== Produit Nom =====
    public String getProduitNom() { return produitNom.get(); }
    public StringProperty produitNomProperty() { return produitNom; }

    // ===== Type =====
    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }

    // ===== Quantité =====
    public int getQuantite() { return quantite.get(); }
    public IntegerProperty quantiteProperty() { return quantite; }

    // ===== Date =====
    public LocalDateTime getDateMouvement() { return dateMouvement.get(); }
    public ObjectProperty<LocalDateTime> dateMouvementProperty() { return dateMouvement; }

    // ===== Référence =====
    public String getReference() { return reference.get(); }
    public StringProperty referenceProperty() { return reference; }
}