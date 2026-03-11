package com.example.examens.controller;

import com.example.examens.model.Produit;
import com.example.examens.util.DBUtil;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;

public class StockController {

    @FXML private TableView<Produit> tableStock;
    @FXML private TableColumn<Produit, Integer> colId;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, String> colDescription;
    @FXML private TableColumn<Produit, Double> colPrix;
    @FXML private TableColumn<Produit, Integer> colQuantite;
    @FXML private TableColumn<Produit, Integer> colSeuil;
    @FXML private TableColumn<Produit, String> colCodeBarre;
    
    @FXML private TextField txtRecherche;
    @FXML private Button btnActualiser, btnAlertes, btnExporterExcel;
    @FXML private Label lblTotal;

    private ObservableList<Produit> stockList = FXCollections.observableArrayList();
    private ObservableList<Produit> stockListFiltered = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colNom.setCellValueFactory(data -> data.getValue().nomProperty());
        colDescription.setCellValueFactory(data -> data.getValue().descriptionProperty());
        colPrix.setCellValueFactory(data -> data.getValue().prixProperty().asObject());
        colQuantite.setCellValueFactory(data -> data.getValue().quantiteProperty().asObject());
        colSeuil.setCellValueFactory(data -> data.getValue().seuilAlerteProperty().asObject());
        colCodeBarre.setCellValueFactory(data -> data.getValue().codeBarreProperty());

        // Colorer en rouge les produits sous le seuil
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

        loadStock();

        // Recherche en temps réel
        if (txtRecherche != null) {
            txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerStock(newVal));
        }

        // Boutons
        if (btnActualiser != null) {
            btnActualiser.setOnAction(e -> loadStock());
        }
        if (btnAlertes != null) {
            btnAlertes.setOnAction(e -> afficherAlertes());
        }
        if (btnExporterExcel != null) {
            btnExporterExcel.setOnAction(e -> exporterExcel());
        }
    }

    private void loadStock() {
        stockList.clear();

        try (Connection conn = DBUtil.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT * FROM produits ORDER BY nom"
            );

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
                stockList.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger le stock");
        }

        stockListFiltered.setAll(stockList);
        tableStock.setItems(stockListFiltered);
        updateTotal();
    }

    private void filtrerStock(String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) {
            stockListFiltered.setAll(stockList);
        } else {
            String lower = recherche.toLowerCase();
            stockListFiltered.setAll(stockList.filtered(p -> 
                p.getNom().toLowerCase().contains(lower) ||
                (p.getDescription() != null && p.getDescription().toLowerCase().contains(lower)) ||
                (p.getCodeBarre() != null && p.getCodeBarre().toLowerCase().contains(lower))
            ));
        }
        updateTotal();
    }

    private void afficherAlertes() {
        ObservableList<Produit> alertes = FXCollections.observableArrayList();
        for (Produit p : stockList) {
            if (p.getQuantite() <= p.getSeuilAlerte()) {
                alertes.add(p);
            }
        }

        if (alertes.isEmpty()) {
            showInfo("Alertes Stock", "Aucun produit en dessous du seuil d'alerte");
        } else {
            StringBuilder message = new StringBuilder("Produits en alerte :\n\n");
            for (Produit p : alertes) {
                message.append(String.format("• %s : %d unités (seuil: %d)\n", 
                    p.getNom(), p.getQuantite(), p.getSeuilAlerte()));
            }
            showWarning("Alertes Stock", message.toString());
        }
    }

    private void exporterExcel() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Stock");

            // Style pour l'entête
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Entête
            Row header = sheet.createRow(0);
            String[] columns = {"ID", "Nom", "Description", "Prix", "Quantité", "Seuil", "Code-Barre"};
            for (int i = 0; i < columns.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            int rowNum = 1;
            for (Produit p : stockList) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(p.getNom());
                row.createCell(2).setCellValue(p.getDescription() != null ? p.getDescription() : "");
                row.createCell(3).setCellValue(p.getPrix());
                row.createCell(4).setCellValue(p.getQuantite());
                row.createCell(5).setCellValue(p.getSeuilAlerte());
                row.createCell(6).setCellValue(p.getCodeBarre() != null ? p.getCodeBarre() : "");
            }

            // Auto-size des colonnes
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Sauvegarde fichier
            File file = new File("Stock_" + System.currentTimeMillis() + ".xlsx");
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

    private void updateTotal() {
        if (lblTotal != null) {
            int enAlerte = (int) stockListFiltered.stream()
                .filter(p -> p.getQuantite() <= p.getSeuilAlerte())
                .count();
            
            double valeurTotale = stockListFiltered.stream()
                .mapToDouble(p -> p.getPrix() * p.getQuantite())
                .sum();
            
            lblTotal.setText(String.format("Total: %d produits (%d en alerte) - Valeur: %.2f €", 
                stockListFiltered.size(), enAlerte, valeurTotale));
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}