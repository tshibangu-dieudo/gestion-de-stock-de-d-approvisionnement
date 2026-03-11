package com.example.examens.controller;

import com.example.examens.model.Historique;
import com.example.examens.util.DBUtil;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;
import java.time.LocalDate;

public class HistoriqueController {

    @FXML private TableView<Historique> tableHistorique;
    @FXML private TableColumn<Historique, Integer> colId;
    @FXML private TableColumn<Historique, String> colProduit;
    @FXML private TableColumn<Historique, String> colType;
    @FXML private TableColumn<Historique, Integer> colQuantite;
    @FXML private TableColumn<Historique, LocalDate> colDate;
    @FXML private TextField txtRecherche;
    @FXML private Button btnActualiser;

    private ObservableList<Historique> historiques = FXCollections.observableArrayList();
    private ObservableList<Historique> historiquesFiltered = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProduit.setCellValueFactory(new PropertyValueFactory<>("produitNom"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        tableHistorique.setItems(historiquesFiltered);

        loadHistorique();

        btnActualiser.setOnAction(e -> loadHistorique());

        txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerHistorique(newVal));
    }

    private void loadHistorique() {
        historiques.clear();
        
        // Requête pour récupérer l'historique depuis les deux sources :
        // 1. Table mouvement (mouvements de stock)
        // 2. Table commande (commandes fournisseurs)
        
        try (Connection conn = DBUtil.getConnection()) {
            
            // Charger les mouvements de stock
            String queryMouvements = "SELECT m.id, p.nom as produit_nom, m.type, " +
                                   "m.quantite, m.date_mouvement as date " +
                                   "FROM mouvement m " +
                                   "JOIN produits p ON m.produit_id = p.id " +
                                   "ORDER BY m.date_mouvement DESC";
            
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery(queryMouvements);
            
            while (rs1.next()) {
                historiques.add(new Historique(
                        rs1.getInt("id"),
                        rs1.getString("produit_nom"),
                        rs1.getString("type"),
                        rs1.getInt("quantite"),
                        rs1.getTimestamp("date").toLocalDateTime().toLocalDate()
                ));
            }
            
            // Charger les commandes
            String queryCommandes = "SELECT c.id, f.nom as fournisseur_nom, 'COMMANDE' as type, " +
                                  "1 as quantite, c.date, c.description " +
                                  "FROM commande c " +
                                  "JOIN fournisseur f ON c.fournisseur_id = f.id " +
                                  "ORDER BY c.date DESC";
            
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(queryCommandes);
            
            while (rs2.next()) {
                String description = rs2.getString("description");
                String produitInfo = description != null ? description : "Commande " + rs2.getString("fournisseur_nom");
                
                historiques.add(new Historique(
                        rs2.getInt("id") + 10000, // Décaler les IDs pour éviter les conflits
                        produitInfo,
                        rs2.getString("type"),
                        rs2.getInt("quantite"),
                        rs2.getDate("date").toLocalDate()
                ));
            }

            historiquesFiltered.setAll(historiques);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger l'historique : " + e.getMessage());
        }
    }

    private void filtrerHistorique(String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) {
            historiquesFiltered.setAll(historiques);
            return;
        }

        String lower = recherche.toLowerCase();
        historiquesFiltered.setAll(
                historiques.filtered(h ->
                        h.getProduitNom().toLowerCase().contains(lower) ||
                        h.getType().toLowerCase().contains(lower) ||
                        String.valueOf(h.getQuantite()).contains(lower)
                )
        );
    }

    private void showAlert(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
