package com.example.examens.controller;

import com.example.examens.model.Mouvement;
import com.example.examens.model.Produit;
import com.example.examens.util.DBUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MouvementController {

    @FXML private TableView<Mouvement> tableMouvements;
    @FXML private TableColumn<Mouvement, Integer> colId;
    @FXML private TableColumn<Mouvement, String> colProduit;
    @FXML private TableColumn<Mouvement, Integer> colQuantite;
    @FXML private TableColumn<Mouvement, String> colType;
    @FXML private TableColumn<Mouvement, String> colDate;
    @FXML private TableColumn<Mouvement, String> colReference;

    @FXML private ComboBox<Produit> comboProduit;
    @FXML private ComboBox<String> comboType;
    @FXML private TextField txtQuantite;
    @FXML private TextField txtReference;
    @FXML private TextField txtRecherche;
    
    @FXML private Button btnAjouter;
    @FXML private Button btnVider;
    @FXML private Button btnExporterExcel;
    @FXML private Button btnActualiser;
    @FXML private Label lblTotal;

    private ObservableList<Mouvement> mouvements = FXCollections.observableArrayList();
    private ObservableList<Mouvement> mouvementsFiltered = FXCollections.observableArrayList();
    private ObservableList<Produit> produitsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colProduit.setCellValueFactory(data -> data.getValue().produitNomProperty());
        colQuantite.setCellValueFactory(data -> data.getValue().quantiteProperty().asObject());
        colType.setCellValueFactory(data -> data.getValue().typeProperty());
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDateMouvement().format(formatter))
        );
        colReference.setCellValueFactory(data -> data.getValue().referenceProperty());

        // Initialiser les types de mouvement
        comboType.setItems(FXCollections.observableArrayList("ENTREE", "SORTIE"));

        loadProduits();
        loadMouvements();

        btnAjouter.setOnAction(e -> ajouterMouvement());
        btnVider.setOnAction(e -> clearForm());
        btnExporterExcel.setOnAction(e -> exporterExcel());
        if (btnActualiser != null) {
            btnActualiser.setOnAction(e -> {
                loadProduits();
                loadMouvements();
            });
        }
        
        if (txtRecherche != null) {
            txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerMouvements(newVal));
        }
    }

    private void loadProduits() {
        produitsList.clear();
        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM produits ORDER BY nom");
            while (rs.next()) {
                Produit p = new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite_stock"),
                        rs.getInt("seuil_alerte"),
                        null,
                        rs.getString("code_barre")
                );
                produitsList.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les produits");
        }
        comboProduit.setItems(produitsList);
    }

    private void loadMouvements() {
        mouvements.clear();
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT m.*, p.nom AS produit_nom FROM mouvement m " +
                    "LEFT JOIN produits p ON m.produit_id = p.id " +
                    "ORDER BY m.date_mouvement DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                mouvements.add(new Mouvement(
                        rs.getInt("id"),
                        rs.getInt("produit_id"),
                        rs.getString("produit_nom"),
                        rs.getString("type"),
                        rs.getInt("quantite"),
                        rs.getTimestamp("date_mouvement").toLocalDateTime(),
                        rs.getString("reference")
                ));
            }
            mouvementsFiltered.setAll(mouvements);
            tableMouvements.setItems(mouvementsFiltered);
            updateTotal();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les mouvements");
        }
    }

    private void ajouterMouvement() {
        // Validation
        if (comboProduit.getValue() == null) {
            showWarning("Validation", "Veuillez sélectionner un produit");
            return;
        }
        if (comboType.getValue() == null) {
            showWarning("Validation", "Veuillez sélectionner un type de mouvement");
            return;
        }
        if (txtQuantite.getText().trim().isEmpty()) {
            showWarning("Validation", "Veuillez saisir une quantité");
            return;
        }

        try {
            int quantite = Integer.parseInt(txtQuantite.getText().trim());
            if (quantite <= 0) {
                showWarning("Validation", "La quantité doit être positive");
                return;
            }

            Produit produit = comboProduit.getValue();
            String type = comboType.getValue();
            String reference = txtReference.getText().trim();

            // Vérifier le stock pour les sorties
            if ("SORTIE".equals(type) && quantite > produit.getQuantite()) {
                showWarning("Stock insuffisant", 
                    String.format("Stock disponible : %d unités\nQuantité demandée : %d unités", 
                    produit.getQuantite(), quantite));
                return;
            }

            // Insérer le mouvement
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "INSERT INTO mouvement (produit_id, type, quantite, date_mouvement, reference) " +
                            "VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, produit.getId());
                stmt.setString(2, type);
                stmt.setInt(3, quantite);
                stmt.setObject(4, LocalDateTime.now());
                stmt.setString(5, reference.isEmpty() ? null : reference);
                stmt.executeUpdate();

                // Mettre à jour le stock
                int nouvelleQuantite = type.equals("ENTREE") ? 
                    produit.getQuantite() + quantite : 
                    produit.getQuantite() - quantite;
                
                String updateSql = "UPDATE produits SET quantite_stock = ? WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, nouvelleQuantite);
                updateStmt.setInt(2, produit.getId());
                updateStmt.executeUpdate();

                showInfo("Succès", "Mouvement ajouté avec succès");
                clearForm();
                loadMouvements();
                loadProduits(); // Recharger pour mettre à jour les quantités

            } catch (Exception e) {
                e.printStackTrace();
                showError("Erreur", "Impossible d'ajouter le mouvement");
            }

        } catch (NumberFormatException e) {
            showWarning("Validation", "La quantité doit être un nombre entier");
        }
    }

    private void clearForm() {
        comboProduit.setValue(null);
        comboType.setValue(null);
        txtQuantite.clear();
        txtReference.clear();
    }

    private void updateTotal() {
        if (lblTotal != null) {
            lblTotal.setText("Total mouvements : " + mouvementsFiltered.size());
        }
    }

    private void filtrerMouvements(String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) {
            mouvementsFiltered.setAll(mouvements);
        } else {
            String lower = recherche.toLowerCase();
            mouvementsFiltered.setAll(mouvements.filtered(m -> 
                m.getProduitNom().toLowerCase().contains(lower) ||
                m.getType().toLowerCase().contains(lower) ||
                (m.getReference() != null && m.getReference().toLowerCase().contains(lower))
            ));
        }
        updateTotal();
    }

    private void exporterExcel() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Mouvements");

            // Entête
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Produit");
            header.createCell(2).setCellValue("Type");
            header.createCell(3).setCellValue("Quantité");
            header.createCell(4).setCellValue("Date");
            header.createCell(5).setCellValue("Référence");

            // Données
            int rowNum = 1;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Mouvement m : mouvements) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(m.getId());
                row.createCell(1).setCellValue(m.getProduitNom());
                row.createCell(2).setCellValue(m.getType());
                row.createCell(3).setCellValue(m.getQuantite());
                row.createCell(4).setCellValue(m.getDateMouvement().format(formatter));
                row.createCell(5).setCellValue(m.getReference() != null ? m.getReference() : "");
            }

            // Auto-size des colonnes
            for (int i = 0; i < 6; i++) sheet.autoSizeColumn(i);

            // Sauvegarde fichier
            File file = new File("Mouvements_" + System.currentTimeMillis() + ".xlsx");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

            // Ouvrir Excel automatiquement
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }

            showInfo("Succès", "Export Excel réussi : " + file.getName());

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'exporter vers Excel");
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
