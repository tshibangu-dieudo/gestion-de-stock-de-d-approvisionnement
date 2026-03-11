package com.example.examens.controller;

import com.example.examens.model.Fournisseur;
import com.example.examens.model.Produit;
import com.example.examens.model.LigneCommande;
import com.example.examens.util.DBUtil;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;

public class CommandeController {

    @FXML private ComboBox<Fournisseur> comboFournisseur;
    @FXML private ComboBox<Produit> comboProduit;
    @FXML private TextField txtQuantite, txtPrix;

    @FXML private Button btnAjouterLigne, btnSupprimerLigne, btnValiderCommande, btnVider;

    @FXML private TableView<LigneCommande> tableLignes;
    @FXML private TableColumn<LigneCommande, String> colProduit;
    @FXML private TableColumn<LigneCommande, Integer> colQuantite;
    @FXML private TableColumn<LigneCommande, Double> colPrix;

    private ObservableList<LigneCommande> lignes = FXCollections.observableArrayList();
    private ObservableList<Fournisseur> fournisseurs = FXCollections.observableArrayList();
    private ObservableList<Produit> produits = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colProduit.setCellValueFactory(data -> data.getValue().produitProperty().get().nomProperty());
        colQuantite.setCellValueFactory(data -> data.getValue().quantiteProperty().asObject());
        colPrix.setCellValueFactory(data -> data.getValue().prixProperty().asObject());

        tableLignes.setItems(lignes);

        loadFournisseurs();
        loadProduits();

        btnAjouterLigne.setOnAction(e -> ajouterLigne());
        btnSupprimerLigne.setOnAction(e -> supprimerLigne());
        btnVider.setOnAction(e -> viderLignes());
        btnValiderCommande.setOnAction(e -> validerCommande());
    }

    private void loadFournisseurs() {
        fournisseurs.clear();
        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM fournisseur");
            while (rs.next()) {
                fournisseurs.add(new Fournisseur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("telephone"),
                        rs.getString("email"),
                        rs.getString("adresse")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        comboFournisseur.setItems(fournisseurs);
    }

    private void loadProduits() {
        produits.clear();
        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM produits");
            while (rs.next()) {
                produits.add(new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite_stock"),
                        rs.getInt("seuil_alerte"),
                        null,
                        rs.getString("code_barre")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        comboProduit.setItems(produits);
    }

    private void ajouterLigne() {
        Produit p = comboProduit.getSelectionModel().getSelectedItem();
        if (p == null || txtQuantite.getText().isEmpty() || txtPrix.getText().isEmpty()) {
            showAlert("Erreur", "Sélectionnez un produit et remplissez quantité/prix !");
            return;
        }

        int q = Integer.parseInt(txtQuantite.getText());
        double prix = Double.parseDouble(txtPrix.getText());

        lignes.add(new LigneCommande(p, q, prix));
        comboProduit.getSelectionModel().clearSelection();
        txtQuantite.clear();
        txtPrix.clear();
    }

    private void supprimerLigne() {
        LigneCommande selected = tableLignes.getSelectionModel().getSelectedItem();
        if (selected != null) lignes.remove(selected);
    }

    private void viderLignes() { lignes.clear(); }

    private void validerCommande() {
        Fournisseur f = comboFournisseur.getSelectionModel().getSelectedItem();
        if (f == null || lignes.isEmpty()) {
            showAlert("Erreur", "Sélectionnez un fournisseur et ajoutez au moins un produit !");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            // Calculer la description des produits
            StringBuilder description = new StringBuilder();
            for (int i = 0; i < lignes.size(); i++) {
                LigneCommande ligne = lignes.get(i);
                description.append(ligne.getProduit().getNom()).append(" (").append(ligne.getQuantite()).append(")");
                if (i < lignes.size() - 1) {
                    description.append(", ");
                }
            }

            // Insérer la commande avec la structure réelle : fournisseur_id, date, description
            PreparedStatement psCommande = conn.prepareStatement(
                    "INSERT INTO commande (fournisseur_id, date, description) VALUES (?, CURDATE(), ?)"
            );
            psCommande.setInt(1, f.getId());
            psCommande.setString(2, description.toString());
            psCommande.executeUpdate();

            conn.commit();
            showAlert("Succès", "Commande enregistrée !");
            viderLignes();
            comboFournisseur.getSelectionModel().clearSelection();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'enregistrer la commande : " + e.getMessage());
        }
    }

    private void showAlert(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre); alert.setHeaderText(null); alert.setContentText(msg);
        alert.showAndWait();
    }
}