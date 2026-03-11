package com.example.examens.controller;

import com.example.examens.util.DBUtil;
import com.example.examens.util.PasswordUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setText("");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs !");
                return;
            }

            // Vérifier l'utilisateur dans la DB
            try (Connection conn = DBUtil.getConnection()) {
                String sql = "SELECT * FROM utilisateurs WHERE username=? AND actif=1";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    String role = rs.getString("role");
                    
                    // Vérifier le mot de passe
                    boolean passwordValid = false;
                    
                    // Vérifier si la colonne salt existe
                    try {
                        String salt = rs.getString("salt");
                        if (salt != null && !salt.isEmpty()) {
                            // Nouveau système avec hachage
                            passwordValid = PasswordUtil.verifyPassword(password, salt, storedPassword);
                        } else {
                            // Ancien système (compatibilité)
                            passwordValid = password.equals(storedPassword);
                        }
                    } catch (Exception ex) {
                        // La colonne salt n'existe pas, utiliser l'ancien système
                        passwordValid = password.equals(storedPassword);
                    }
                    
                    if (passwordValid) {
                        redirectByRole(role);
                    } else {
                        errorLabel.setText("Identifiant ou mot de passe incorrect !");
                    }
                } else {
                    errorLabel.setText("Identifiant ou mot de passe incorrect !");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                errorLabel.setText("Erreur connexion à la base !");
            }
        });
    }

    /**
     * Redirige l'utilisateur selon son rôle
     */
    private void redirectByRole(String role) {
        try {
            FXMLLoader loader = new FXMLLoader();

            // Choisir le dashboard selon le rôle
            if ("admin".equalsIgnoreCase(role)) {
                loader.setLocation(getClass().getResource("/fxml/dashboard.fxml"));
            } else if ("magasinier".equalsIgnoreCase(role)) {
                loader.setLocation(getClass().getResource("/fxml/DashboardMagasinier.fxml"));
            } else {
                errorLabel.setText("Rôle non reconnu !");
                return;
            }

            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Dashboard - " + role.toUpperCase());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Impossible de charger le dashboard !");
        }
    }
}