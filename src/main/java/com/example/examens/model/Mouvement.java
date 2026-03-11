package com.example.examens.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class Mouvement {

    private final IntegerProperty id;
    private final IntegerProperty produitId;
    private final StringProperty produitNom;
    private final StringProperty type;
    private final IntegerProperty quantite;
    private final ObjectProperty<LocalDateTime> dateMouvement;
    private final StringProperty reference;

    public Mouvement(int id, int produitId, String produitNom, String type, int quantite,
                     LocalDateTime dateMouvement, String reference) {
        this.id = new SimpleIntegerProperty(id);
        this.produitId = new SimpleIntegerProperty(produitId);
        this.produitNom = new SimpleStringProperty(produitNom);
        this.type = new SimpleStringProperty(type);
        this.quantite = new SimpleIntegerProperty(quantite);
        this.dateMouvement = new SimpleObjectProperty<>(dateMouvement);
        this.reference = new SimpleStringProperty(reference);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public int getProduitId() { return produitId.get(); }
    public IntegerProperty produitIdProperty() { return produitId; }

    public String getProduitNom() { return produitNom.get(); }
    public StringProperty produitNomProperty() { return produitNom; }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }

    public int getQuantite() { return quantite.get(); }
    public IntegerProperty quantiteProperty() { return quantite; }

    public LocalDateTime getDateMouvement() { return dateMouvement.get(); }
    public ObjectProperty<LocalDateTime> dateMouvementProperty() { return dateMouvement; }

    public String getReference() { return reference.get(); }
    public StringProperty referenceProperty() { return reference; }
}