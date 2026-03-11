package com.example.examens.controller;

import com.example.examens.model.Fournisseur;
import com.example.examens.util.DBUtil;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;
import java.util.Optional;
import java.util.regex.Pattern;

public class FournisseurController {

    @FXML private TextField txtNom, txtTelephone, txtEmail, txtAdresse, txtRecherche;
    @FXML private TableView<Fournisseur> tableFournisseur;
    @FXML private TableColumn<Fournisseur, Integer> colId;
    @FXML private TableColumn<Fournisseur, String> colNom, colTelephone, colEmail, colAdresse;
    @FXML private Button btnAjouter, btnModifier, btnSupprimer, btnVider, btnActualiser;
    @FXML private Label lblTotal;

    private ObservableList<Fournisseur> liste = FXCollections.observableArrayList();
    private ObservableList<Fournisseur> listeFiltree = FXCollections.observableArrayList();
    private int idSelectionne = -1;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[0-9\\s\\-\\+\\(\\)]{10,}$"
    );

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colNom.setCellValueFactory(data -> data.getValue().nomProperty());
        colTelephone.setCellValueFactory(data -> data.getValue().telephoneProperty());
        colEmail.setCellValueFactory(data -> data.getValue().emailProperty());
        colAdresse.setCellValueFactory(data -> data.getValue().adresseProperty());

        chargerFournisseurs();

        tableFournisseur.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                idSelectionne = newSel.getId();
                txtNom.setText(newSel.getNom());
                txtTelephone.setText(newSel.getTelephone());
                txtEmail.setText(newSel.getEmail());
                txtAdresse.setText(newSel.getAdresse());
            }
        });

        // Recherche en temps réel
        if (txtRecherche != null) {
            txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerFournisseurs(newVal));
        }

        // Boutons
        if (btnAjouter != null) btnAjouter.setOnAction(e -> ajouterFournisseur());
        if (btnModifier != null) btnModifier.setOnAction(e -> modifierFournisseur());
        if (btnSupprimer != null) btnSupprimer.setOnAction(e -> supprimerFournisseur());
        if (btnVider != null) btnVider.setOnAction(e -> viderChamps());
        if (btnActualiser != null) btnActualiser.setOnAction(e -> chargerFournisseurs());
    }

    private void chargerFournisseurs() {
        liste.clear();
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM fournisseur ORDER BY nom";
            ResultSet rs = conn.prepareStatement(sql).executeQuery();

            while (rs.next()) {
                liste.add(new Fournisseur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("telephone"),
                        rs.getString("email"),
                        rs.getString("adresse")
                ));
            }

            listeFiltree.setAll(liste);
            tableFournisseur.setItems(listeFiltree);
            updateTotal();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les fournisseurs");
        }
    }

    private void filtrerFournisseurs(String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) {
            listeFiltree.setAll(liste);
        } else {
            String lower = recherche.toLowerCase();
            listeFiltree.setAll(liste.filtered(f -> 
                f.getNom().toLowerCase().contains(lower) ||
                (f.getTelephone() != null && f.getTelephone().toLowerCase().contains(lower)) ||
                (f.getEmail() != null && f.getEmail().toLowerCase().contains(lower)) ||
                (f.getAdresse() != null && f.getAdresse().toLowerCase().contains(lower))
            ));
        }
        updateTotal();
    }

    private void ajouterFournisseur() {
        if (!validerFormulaire()) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtNom.getText().trim());
            ps.setString(2, txtTelephone.getText().trim());
            ps.setString(3, txtEmail.getText().trim());
            ps.setString(4, txtAdresse.getText().trim());
            ps.executeUpdate();

            showInfo("Succès", "Fournisseur ajouté avec succès");
            chargerFournisseurs();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ajouter le fournisseur");
        }
    }

    private void modifierFournisseur() {
        if (idSelectionne == -1) {
            showWarning("Sélection", "Veuillez sélectionner un fournisseur à modifier");
            return;
        }

        if (!validerFormulaire()) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "UPDATE fournisseur SET nom=?, telephone=?, email=?, adresse=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtNom.getText().trim());
            ps.setString(2, txtTelephone.getText().trim());
            ps.setString(3, txtEmail.getText().trim());
            ps.setString(4, txtAdresse.getText().trim());
            ps.setInt(5, idSelectionne);
            ps.executeUpdate();

            showInfo("Succès", "Fournisseur modifié avec succès");
            chargerFournisseurs();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de modifier le fournisseur");
        }
    }

    private void supprimerFournisseur() {
        if (idSelectionne == -1) {
            showWarning("Sélection", "Veuillez sélectionner un fournisseur à supprimer");
            return;
        }

        // Vérifier si le fournisseur a des commandes
        if (fournisseurADesCommandes(idSelectionne)) {
            showWarning("Suppression impossible", 
                "Ce fournisseur a des commandes associées.\n" +
                "Veuillez d'abord supprimer les commandes.");
            return;
        }

        // Confirmation
        Fournisseur selected = tableFournisseur.getSelectionModel().getSelectedItem();
        if (!confirmerSuppression("le fournisseur \"" + selected.getNom() + "\"")) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "DELETE FROM fournisseur WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idSelectionne);
            ps.executeUpdate();

            showInfo("Succès", "Fournisseur supprimé avec succès");
            chargerFournisseurs();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de supprimer le fournisseur");
        }
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();

        if (txtNom.getText().trim().isEmpty()) {
            erreurs.append("• Le nom est obligatoire\n");
        }

        if (txtTelephone.getText().trim().isEmpty()) {
            erreurs.append("• Le téléphone est obligatoire\n");
        } else if (!PHONE_PATTERN.matcher(txtTelephone.getText().trim()).matches()) {
            erreurs.append("• Le format du téléphone est invalide\n");
        }

        if (txtEmail.getText().trim().isEmpty()) {
            erreurs.append("• L'email est obligatoire\n");
        } else if (!EMAIL_PATTERN.matcher(txtEmail.getText().trim()).matches()) {
            erreurs.append("• Le format de l'email est invalide\n");
        }

        if (txtAdresse.getText().trim().isEmpty()) {
            erreurs.append("• L'adresse est obligatoire\n");
        }

        if (erreurs.length() > 0) {
            showWarning("Validation", erreurs.toString());
            return false;
        }

        return true;
    }

    private boolean fournisseurADesCommandes(int fournisseurId) {
        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM commande WHERE fournisseur_id = ?");
            ps.setInt(1, fournisseurId);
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
        txtTelephone.clear();
        txtEmail.clear();
        txtAdresse.clear();
        idSelectionne = -1;
        tableFournisseur.getSelectionModel().clearSelection();
    }

    private void updateTotal() {
        if (lblTotal != null) {
            lblTotal.setText("Total fournisseurs : " + listeFiltree.size());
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