package com.example.examens.controller;

import com.example.examens.model.Produit;
import com.example.examens.model.Categorie;
import com.example.examens.util.DBUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.EAN13Writer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;
import java.util.Random;

public class ProduitController {

    @FXML private TextField txtNom, txtPrix, txtQuantite, txtSeuil, txtRecherche;
    @FXML private TextArea txtDescription;
    @FXML private ComboBox<Categorie> comboCategorie;
    @FXML private ComboBox<String> comboFiltreCategorie;

    @FXML private Button btnAjouter, btnModifier, btnSupprimer, btnVider, btnActualiser, btnGenererCodeBarre;

    @FXML private TableView<Produit> tableProduit;
    @FXML private TableColumn<Produit, Integer> colId;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, String> colDescription;
    @FXML private TableColumn<Produit, Double> colPrix;
    @FXML private TableColumn<Produit, Integer> colQuantite;
    @FXML private TableColumn<Produit, Integer> colSeuil;
    @FXML private TableColumn<Produit, String> colCategorie;
    @FXML private TableColumn<Produit, String> colCodeBarre;
    
    @FXML private Label lblTotal;
    @FXML private Label lblCodeBarre;

    private ObservableList<Produit> produitList = FXCollections.observableArrayList();
    private ObservableList<Produit> produitListFiltered = FXCollections.observableArrayList();
    private ObservableList<Categorie> categorieList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Liaison des colonnes
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colNom.setCellValueFactory(data -> data.getValue().nomProperty());
        colDescription.setCellValueFactory(data -> data.getValue().descriptionProperty());
        colPrix.setCellValueFactory(data -> data.getValue().prixProperty().asObject());
        colQuantite.setCellValueFactory(data -> data.getValue().quantiteProperty().asObject());
        colSeuil.setCellValueFactory(data -> data.getValue().seuilAlerteProperty().asObject());
        colCategorie.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getCategorie() != null ? data.getValue().getCategorieNom() : "N/A")
        );
        colCodeBarre.setCellValueFactory(data -> data.getValue().codeBarreProperty());

        // Colorer les produits en alerte
        colQuantite.setCellFactory(column -> new TableCell<Produit, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Produit produit = getTableView().getItems().get(getIndex());
                    if (item <= produit.getSeuilAlerte()) {
                        setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Charger les données
        loadCategories();
        loadProduits();

        // Sélection d'un produit
        tableProduit.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtNom.setText(newSel.getNom());
                txtDescription.setText(newSel.getDescription());
                txtPrix.setText(String.valueOf(newSel.getPrix()));
                txtQuantite.setText(String.valueOf(newSel.getQuantite()));
                txtSeuil.setText(String.valueOf(newSel.getSeuilAlerte()));
                comboCategorie.getSelectionModel().select(newSel.getCategorie());
                if (lblCodeBarre != null) {
                    lblCodeBarre.setText(newSel.getCodeBarre() != null ? newSel.getCodeBarre() : "");
                }
            }
        });

        // Recherche en temps réel
        if (txtRecherche != null) {
            txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerProduits());
        }

        // Filtre par catégorie
        if (comboFiltreCategorie != null) {
            comboFiltreCategorie.valueProperty().addListener((obs, oldVal, newVal) -> filtrerProduits());
        }

        // Actions des boutons
        btnAjouter.setOnAction(e -> ajouterProduit());
        btnModifier.setOnAction(e -> modifierProduit());
        btnSupprimer.setOnAction(e -> supprimerProduit());
        btnVider.setOnAction(e -> viderChamps());
        if (btnActualiser != null) {
            btnActualiser.setOnAction(e -> loadProduits());
        }
        if (btnGenererCodeBarre != null) {
            btnGenererCodeBarre.setOnAction(e -> genererCodeBarre());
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
        comboCategorie.setItems(categorieList);
        
        // Remplir le filtre de catégories
        if (comboFiltreCategorie != null) {
            ObservableList<String> categories = FXCollections.observableArrayList("Toutes");
            for (Categorie c : categorieList) {
                categories.add(c.getNom());
            }
            comboFiltreCategorie.setItems(categories);
            comboFiltreCategorie.setValue("Toutes");
        }
    }

    private void loadProduits() {
        produitList.clear();
        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT p.*, c.nom AS categorie_nom FROM produits p " +
                    "LEFT JOIN categorie c ON p.categorie_id = c.id " +
                    "ORDER BY p.nom"
            );

            while (rs.next()) {
                Categorie categorie = null;
                if (rs.getInt("categorie_id") != 0) {
                    categorie = new Categorie(
                            rs.getInt("categorie_id"),
                            rs.getString("categorie_nom"),
                            ""
                    );
                }

                Produit p = new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite_stock"),
                        rs.getInt("seuil_alerte"),
                        categorie,
                        rs.getString("code_barre")
                );

                produitList.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les produits");
        }

        produitListFiltered.setAll(produitList);
        tableProduit.setItems(produitListFiltered);
        updateTotal();
    }

    private void filtrerProduits() {
        String recherche = txtRecherche != null ? txtRecherche.getText() : "";
        String categorieFiltre = comboFiltreCategorie != null ? comboFiltreCategorie.getValue() : "Toutes";

        if ((recherche == null || recherche.trim().isEmpty()) && 
            (categorieFiltre == null || categorieFiltre.equals("Toutes"))) {
            produitListFiltered.setAll(produitList);
        } else {
            String lower = recherche != null ? recherche.toLowerCase() : "";
            produitListFiltered.setAll(produitList.filtered(p -> {
                boolean matchRecherche = recherche == null || recherche.trim().isEmpty() ||
                    p.getNom().toLowerCase().contains(lower) ||
                    (p.getDescription() != null && p.getDescription().toLowerCase().contains(lower)) ||
                    (p.getCodeBarre() != null && p.getCodeBarre().toLowerCase().contains(lower));
                
                boolean matchCategorie = categorieFiltre == null || categorieFiltre.equals("Toutes") ||
                    (p.getCategorie() != null && p.getCategorieNom().equals(categorieFiltre));
                
                return matchRecherche && matchCategorie;
            }));
        }
        updateTotal();
    }

    private void ajouterProduit() {
        if (!validerFormulaire()) {
            return;
        }

        try {
            String nom = txtNom.getText().trim();
            String desc = txtDescription.getText().trim();
            double prix = Double.parseDouble(txtPrix.getText().trim());
            int quant = Integer.parseInt(txtQuantite.getText().trim());
            int seuil = txtSeuil.getText().trim().isEmpty() ? 10 : Integer.parseInt(txtSeuil.getText().trim());
            Categorie selectedCat = comboCategorie.getSelectionModel().getSelectedItem();

            String codeBarre = lblCodeBarre != null && !lblCodeBarre.getText().isEmpty() ? 
                lblCodeBarre.getText() : genererCodeBarreEAN13();

            try (Connection conn = DBUtil.getConnection()) {
                // Insérer le produit
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO produits (nom, description, prix, quantite_stock, seuil_alerte, categorie_id, code_barre) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                        PreparedStatement.RETURN_GENERATED_KEYS
                );

                ps.setString(1, nom);
                ps.setString(2, desc);
                ps.setDouble(3, prix);
                ps.setInt(4, quant);
                ps.setInt(5, seuil);
                ps.setInt(6, selectedCat != null ? selectedCat.getId() : 0);
                ps.setString(7, codeBarre);
                ps.executeUpdate();
                
                // Récupérer l'ID du produit créé
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next() && quant > 0) {
                    int produitId = generatedKeys.getInt(1);
                    
                    // Créer automatiquement un mouvement ENTREE pour le stock initial
                    PreparedStatement psMouvement = conn.prepareStatement(
                        "INSERT INTO mouvement (produit_id, type, quantite, date_mouvement, reference) " +
                        "VALUES (?, 'ENTREE', ?, NOW(), ?)"
                    );
                    psMouvement.setInt(1, produitId);
                    psMouvement.setInt(2, quant);
                    psMouvement.setString(3, "Stock initial - Création produit");
                    psMouvement.executeUpdate();
                }
                
                showInfo("Succès", "Produit ajouté avec succès" + (quant > 0 ? "\nMouvement d'entrée créé automatiquement" : ""));
            }

            loadProduits();
            viderChamps();

        } catch (NumberFormatException e) {
            showError("Erreur", "Vérifiez les valeurs numériques !");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ajouter le produit");
        }
    }

    private void modifierProduit() {
        Produit selected = tableProduit.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un produit à modifier");
            return;
        }

        if (!validerFormulaire()) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE produits SET nom=?, description=?, prix=?, quantite_stock=?, seuil_alerte=?, categorie_id=? WHERE id=?"
            );

            ps.setString(1, txtNom.getText().trim());
            ps.setString(2, txtDescription.getText().trim());
            ps.setDouble(3, Double.parseDouble(txtPrix.getText().trim()));
            ps.setInt(4, Integer.parseInt(txtQuantite.getText().trim()));
            ps.setInt(5, txtSeuil.getText().trim().isEmpty() ? 10 : Integer.parseInt(txtSeuil.getText().trim()));
            Categorie cat = comboCategorie.getSelectionModel().getSelectedItem();
            ps.setInt(6, cat != null ? cat.getId() : 0);
            ps.setInt(7, selected.getId());

            ps.executeUpdate();
            showInfo("Succès", "Produit modifié avec succès");
            loadProduits();
            viderChamps();

        } catch (NumberFormatException e) {
            showError("Erreur", "Vérifiez les valeurs numériques !");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Modification échouée !");
        }
    }

    private void supprimerProduit() {
        Produit selected = tableProduit.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un produit à supprimer");
            return;
        }

        // Confirmation
        if (!confirmerSuppression("le produit \"" + selected.getNom() + "\"")) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM produits WHERE id=?");
            ps.setInt(1, selected.getId());
            ps.executeUpdate();

            showInfo("Succès", "Produit supprimé avec succès");
            loadProduits();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de supprimer le produit");
        }
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();

        if (txtNom.getText().trim().isEmpty()) {
            erreurs.append("• Le nom est obligatoire\n");
        }

        if (txtPrix.getText().trim().isEmpty()) {
            erreurs.append("• Le prix est obligatoire\n");
        } else {
            try {
                double prix = Double.parseDouble(txtPrix.getText().trim());
                if (prix < 0) {
                    erreurs.append("• Le prix ne peut pas être négatif\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("• Le prix doit être un nombre valide\n");
            }
        }

        if (txtQuantite.getText().trim().isEmpty()) {
            erreurs.append("• La quantité est obligatoire\n");
        } else {
            try {
                int quant = Integer.parseInt(txtQuantite.getText().trim());
                if (quant < 0) {
                    erreurs.append("• La quantité ne peut pas être négative\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("• La quantité doit être un nombre entier\n");
            }
        }

        if (!txtSeuil.getText().trim().isEmpty()) {
            try {
                int seuil = Integer.parseInt(txtSeuil.getText().trim());
                if (seuil < 0) {
                    erreurs.append("• Le seuil d'alerte ne peut pas être négatif\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("• Le seuil d'alerte doit être un nombre entier\n");
            }
        }

        if (comboCategorie.getSelectionModel().getSelectedItem() == null) {
            erreurs.append("• La catégorie est obligatoire\n");
        }

        if (erreurs.length() > 0) {
            showWarning("Validation", erreurs.toString());
            return false;
        }

        return true;
    }

    private void genererCodeBarre() {
        String code = genererCodeBarreEAN13();
        if (lblCodeBarre != null) {
            lblCodeBarre.setText(code);
        }
        
        // Générer l'image du code-barre
        try {
            EAN13Writer barcodeWriter = new EAN13Writer();
            BitMatrix bitMatrix = barcodeWriter.encode(code, BarcodeFormat.EAN_13, 300, 150);
            
            Path path = FileSystems.getDefault().getPath("barcode_" + code + ".png");
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            
            showInfo("Code-barre généré", "Code: " + code + "\nImage sauvegardée: " + path.getFileName());
        } catch (Exception e) {
            e.printStackTrace();
            showWarning("Avertissement", "Code généré: " + code + "\nMais impossible de créer l'image");
        }
    }

    private String genererCodeBarreEAN13() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        // Générer 12 chiffres
        for (int i = 0; i < 12; i++) {
            code.append(random.nextInt(10));
        }
        
        // Calculer le chiffre de contrôle
        int checksum = calculerChecksumEAN13(code.toString());
        code.append(checksum);
        
        return code.toString();
    }

    private int calculerChecksumEAN13(String code) {
        int sum = 0;
        for (int i = 0; i < code.length(); i++) {
            int digit = Character.getNumericValue(code.charAt(i));
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return (10 - (sum % 10)) % 10;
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
        txtPrix.clear();
        txtQuantite.clear();
        txtSeuil.clear();
        comboCategorie.getSelectionModel().clearSelection();
        tableProduit.getSelectionModel().clearSelection();
        if (lblCodeBarre != null) {
            lblCodeBarre.setText("");
        }
    }

    private void updateTotal() {
        if (lblTotal != null) {
            int enAlerte = (int) produitListFiltered.stream()
                .filter(p -> p.getQuantite() <= p.getSeuilAlerte())
                .count();
            lblTotal.setText(String.format("Total: %d produits (%d en alerte)", 
                produitListFiltered.size(), enAlerte));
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
