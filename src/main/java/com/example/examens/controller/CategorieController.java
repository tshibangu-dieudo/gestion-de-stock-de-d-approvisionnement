package com.example.examens.controller;

import com.example.examens.util.DBUtil;
import com.example.examens.model.Categorie;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class CategorieController {

    @FXML private TextField txtNom;
    @FXML private TextArea txtDescription;
    @FXML private TextField txtRecherche;

    @FXML private Button btnAjouter, btnModifier, btnSupprimer, btnVider, btnActualiser;

    @FXML private TableView<Categorie> tableCategorie;
    @FXML private TableColumn<Categorie, Integer> colId;
    @FXML private TableColumn<Categorie, String> colNom;
    @FXML private TableColumn<Categorie, String> colDescription;
    
    @FXML private Label lblTotal;

    private ObservableList<Categorie> categorieList = FXCollections.observableArrayList();
    private ObservableList<Categorie> categorieListFiltered = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Lier les colonnes
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colNom.setCellValueFactory(data -> data.getValue().nomProperty());
        colDescription.setCellValueFactory(data -> data.getValue().descriptionProperty());

        // Charger les données
        loadCategories();

        // Sélection TableView -> remplir formulaire
        tableCategorie.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtNom.setText(newSel.getNom());
                txtDescription.setText(newSel.getDescription());
            }
        });

        // Recherche en temps réel
        if (txtRecherche != null) {
            txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerCategories(newVal));
        }

        // Boutons
        btnAjouter.setOnAction(e -> ajouterCategorie());
        btnModifier.setOnAction(e -> modifierCategorie());
        btnSupprimer.setOnAction(e -> supprimerCategorie());
        btnVider.setOnAction(e -> viderChamps());
        if (btnActualiser != null) {
            btnActualiser.setOnAction(e -> loadCategories());
        }
    }

    private void loadCategories() {
        categorieList.clear();
        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM categorie ORDER BY nom");
            while (rs.next()) {
                Categorie c = new Categorie(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description")
                );
                categorieList.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les catégories");
        }
        categorieListFiltered.setAll(categorieList);
        tableCategorie.setItems(categorieListFiltered);
        updateTotal();
    }

    private void filtrerCategories(String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) {
            categorieListFiltered.setAll(categorieList);
        } else {
            String lower = recherche.toLowerCase();
            categorieListFiltered.setAll(categorieList.filtered(c -> 
                c.getNom().toLowerCase().contains(lower) ||
                (c.getDescription() != null && c.getDescription().toLowerCase().contains(lower))
            ));
        }
        updateTotal();
    }

    private void ajouterCategorie() {
        // Validation
        if (!validerFormulaire()) {
            return;
        }

        String nom = txtNom.getText().trim();
        String desc = txtDescription.getText().trim();

        // Vérifier si le nom existe déjà
        if (nomExiste(nom, -1)) {
            showWarning("Doublon", "Une catégorie avec ce nom existe déjà !");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO categorie (nom, description) VALUES (?, ?)");
            ps.setString(1, nom);
            ps.setString(2, desc);
            ps.executeUpdate();
            
            showInfo("Succès", "Catégorie ajoutée avec succès");
            loadCategories();
            viderChamps();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ajouter la catégorie");
        }
    }

    private void modifierCategorie() {
        Categorie selected = tableCategorie.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner une catégorie à modifier");
            return;
        }

        // Validation
        if (!validerFormulaire()) {
            return;
        }

        String nom = txtNom.getText().trim();
        String desc = txtDescription.getText().trim();

        // Vérifier si le nom existe déjà (sauf pour la catégorie actuelle)
        if (nomExiste(nom, selected.getId())) {
            showWarning("Doublon", "Une autre catégorie avec ce nom existe déjà !");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE categorie SET nom=?, description=? WHERE id=?");
            ps.setString(1, nom);
            ps.setString(2, desc);
            ps.setInt(3, selected.getId());
            ps.executeUpdate();
            
            showInfo("Succès", "Catégorie modifiée avec succès");
            loadCategories();
            viderChamps();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de modifier la catégorie");
        }
    }

    private void supprimerCategorie() {
        Categorie selected = tableCategorie.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner une catégorie à supprimer");
            return;
        }

        // Vérifier si la catégorie est utilisée
        if (categorieEstUtilisee(selected.getId())) {
            showWarning("Suppression impossible", 
                "Cette catégorie est utilisée par des produits.\n" +
                "Veuillez d'abord supprimer ou réaffecter les produits.");
            return;
        }

        // Confirmation
        if (!confirmerSuppression("la catégorie \"" + selected.getNom() + "\"")) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM categorie WHERE id=?");
            ps.setInt(1, selected.getId());
            ps.executeUpdate();
            
            showInfo("Succès", "Catégorie supprimée avec succès");
            loadCategories();
            viderChamps();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de supprimer la catégorie");
        }
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();

        if (txtNom.getText().trim().isEmpty()) {
            erreurs.append("• Le nom est obligatoire\n");
        } else if (txtNom.getText().trim().length() < 2) {
            erreurs.append("• Le nom doit contenir au moins 2 caractères\n");
        } else if (txtNom.getText().trim().length() > 100) {
            erreurs.append("• Le nom ne peut pas dépasser 100 caractères\n");
        }

        if (erreurs.length() > 0) {
            showWarning("Validation", erreurs.toString());
            return false;
        }

        return true;
    }

    private boolean nomExiste(String nom, int idExclure) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = idExclure == -1 ? 
                "SELECT COUNT(*) FROM categorie WHERE nom = ?" :
                "SELECT COUNT(*) FROM categorie WHERE nom = ? AND id != ?";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nom);
            if (idExclure != -1) {
                ps.setInt(2, idExclure);
            }
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean categorieEstUtilisee(int categorieId) {
        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM produits WHERE categorie_id = ?");
            ps.setInt(1, categorieId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean confirmerSuppression(String item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer " + item + " ?");
        alert.setContentText("Cette action est irréversible.");
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void viderChamps() {
        txtNom.clear();
        txtDescription.clear();
        tableCategorie.getSelectionModel().clearSelection();
    }

    private void updateTotal() {
        if (lblTotal != null) {
            lblTotal.setText("Total catégories : " + categorieListFiltered.size());
        }
    }

    private void showError(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showWarning(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}