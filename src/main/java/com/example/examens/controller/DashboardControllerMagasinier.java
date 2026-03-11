package com.example.examens.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

public class DashboardControllerMagasinier {

    @FXML private StackPane contentPane;
    @FXML private Button btnAccueil, btnStock, btnMouvements, btnDeconnexion;

    @FXML
    public void initialize() {
        // Page d'accueil par défaut
        showAccueil();

        // Boutons menu
        btnAccueil.setOnAction(e -> showAccueil());
        btnStock.setOnAction(e -> loadScreen("/fxml/StockMagasinier.fxml"));
        btnMouvements.setOnAction(e -> loadScreen("/fxml/MouvementMagasinier.fxml"));
        btnDeconnexion.setOnAction(e -> deconnexion());
    }

    private void showAccueil() {
        Label accueil = new Label("Bienvenue Magasinier\n\nUtilisez le menu pour accéder aux fonctionnalités");
        accueil.setStyle("-fx-font-size: 20px; -fx-text-fill: #2c3e50; -fx-text-alignment: center;");
        contentPane.getChildren().setAll(accueil);
    }

    private void loadScreen(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node node = loader.load();
            contentPane.getChildren().setAll(node);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger l'écran : " + fxmlPath);
        }
    }

    private void deconnexion() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Voulez-vous vraiment vous déconnecter ?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
                Scene scene = new Scene(loader.load());
                scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                
                Stage stage = (Stage) btnDeconnexion.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Connexion - Gestion Stock");
            } catch (Exception e) {
                e.printStackTrace();
                showError("Erreur", "Impossible de retourner à l'écran de connexion");
            }
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}