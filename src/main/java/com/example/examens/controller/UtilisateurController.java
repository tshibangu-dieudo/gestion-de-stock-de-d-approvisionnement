package com.example.examens.controller;

import com.example.examens.util.DBUtil;
import com.example.examens.util.PasswordUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.beans.property.*;

import java.sql.*;
import java.util.Optional;

public class UtilisateurController {

    @FXML private TextField txtNom, txtUsername, txtRecherche;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> comboStatut;
    @FXML private ComboBox<String> comboRole;
    @FXML private ComboBox<String> comboFiltreRole;

    @FXML private Button btnAjouter, btnModifier, btnSupprimer, btnVider, btnActualiser;

    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, Integer> colId;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colUsername;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, String> colStatut;
    
    @FXML private Label lblTotal;

    private ObservableList<Utilisateur> utilisateurs = FXCollections.observableArrayList();
    private ObservableList<Utilisateur> utilisateursFiltres = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        comboStatut.getItems().addAll("Actif", "Inactif");
        comboRole.getItems().addAll("admin", "magasinier");
        
        if (comboFiltreRole != null) {
            comboFiltreRole.getItems().addAll("Tous", "admin", "magasinier");
            comboFiltreRole.setValue("Tous");
            comboFiltreRole.valueProperty().addListener((obs, oldVal, newVal) -> filtrerUtilisateurs());
        }

        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colNom.setCellValueFactory(data -> data.getValue().nomProperty());
        colUsername.setCellValueFactory(data -> data.getValue().usernameProperty());
        colRole.setCellValueFactory(data -> data.getValue().roleProperty());
        colStatut.setCellValueFactory(data -> data.getValue().statutProperty());

        loadUtilisateurs();

        tableUtilisateurs.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                txtNom.setText(selected.getNom());
                txtUsername.setText(selected.getUsername());
                comboRole.setValue(selected.getRole());
                comboStatut.setValue(selected.getStatut());
                txtPassword.clear(); // Ne pas afficher le mot de passe
            }
        });

        // Recherche en temps réel
        if (txtRecherche != null) {
            txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> filtrerUtilisateurs());
        }

        // Boutons
        if (btnAjouter != null) btnAjouter.setOnAction(e -> ajouter());
        if (btnModifier != null) btnModifier.setOnAction(e -> modifier());
        if (btnSupprimer != null) btnSupprimer.setOnAction(e -> supprimer());
        if (btnVider != null) btnVider.setOnAction(e -> viderChamps());
        if (btnActualiser != null) btnActualiser.setOnAction(e -> loadUtilisateurs());
    }

    private void loadUtilisateurs() {
        utilisateurs.clear();

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM utilisateurs ORDER BY nom";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                utilisateurs.add(new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getBoolean("actif")
                ));
            }

            utilisateursFiltres.setAll(utilisateurs);
            tableUtilisateurs.setItems(utilisateursFiltres);
            updateTotal();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les utilisateurs");
        }
    }

    private void filtrerUtilisateurs() {
        String recherche = txtRecherche != null ? txtRecherche.getText() : "";
        String roleFiltre = comboFiltreRole != null ? comboFiltreRole.getValue() : "Tous";

        if ((recherche == null || recherche.trim().isEmpty()) && 
            (roleFiltre == null || roleFiltre.equals("Tous"))) {
            utilisateursFiltres.setAll(utilisateurs);
        } else {
            String lower = recherche != null ? recherche.toLowerCase() : "";
            utilisateursFiltres.setAll(utilisateurs.filtered(u -> {
                boolean matchRecherche = recherche == null || recherche.trim().isEmpty() ||
                    u.getNom().toLowerCase().contains(lower) ||
                    u.getUsername().toLowerCase().contains(lower);
                
                boolean matchRole = roleFiltre == null || roleFiltre.equals("Tous") ||
                    u.getRole().equals(roleFiltre);
                
                return matchRecherche && matchRole;
            }));
        }
        updateTotal();
    }

    private void ajouter() {
        if (!validerFormulaire(true)) {
            return;
        }

        // Vérifier si l'username existe déjà
        if (usernameExiste(txtUsername.getText().trim(), -1)) {
            showWarning("Doublon", "Ce username est déjà utilisé !");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            // Vérifier si la colonne salt existe
            boolean hasSaltColumn = checkSaltColumnExists(conn);

            if (hasSaltColumn) {
                // Nouveau système avec hachage
                String salt = PasswordUtil.generateSalt();
                String hashedPassword = PasswordUtil.hashPassword(txtPassword.getText(), salt);

                String sql = "INSERT INTO utilisateurs(nom, username, password, salt, role, actif) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtNom.getText().trim());
                ps.setString(2, txtUsername.getText().trim());
                ps.setString(3, hashedPassword);
                ps.setString(4, salt);
                ps.setString(5, comboRole.getValue());
                ps.setBoolean(6, comboStatut.getValue().equals("Actif"));
                ps.executeUpdate();
            } else {
                // Ancien système sans hachage
                String sql = "INSERT INTO utilisateurs(nom, username, password, role, actif) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtNom.getText().trim());
                ps.setString(2, txtUsername.getText().trim());
                ps.setString(3, txtPassword.getText());
                ps.setString(4, comboRole.getValue());
                ps.setBoolean(5, comboStatut.getValue().equals("Actif"));
                ps.executeUpdate();
            }

            showInfo("Succès", "Utilisateur ajouté avec succès");
            loadUtilisateurs();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ajouter l'utilisateur");
        }
    }

    private void modifier() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un utilisateur à modifier");
            return;
        }

        if (!validerFormulaire(false)) {
            return;
        }

        // Vérifier si l'username existe déjà (sauf pour l'utilisateur actuel)
        if (usernameExiste(txtUsername.getText().trim(), selected.getId())) {
            showWarning("Doublon", "Ce username est déjà utilisé par un autre utilisateur !");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            // Vérifier si la colonne salt existe
            boolean hasSaltColumn = checkSaltColumnExists(conn);
            
            String sql;
            PreparedStatement ps;

            // Si un nouveau mot de passe est fourni
            if (!txtPassword.getText().isEmpty()) {
                if (hasSaltColumn) {
                    // Avec hachage
                    String salt = PasswordUtil.generateSalt();
                    String hashedPassword = PasswordUtil.hashPassword(txtPassword.getText(), salt);
                    
                    sql = "UPDATE utilisateurs SET nom=?, username=?, password=?, salt=?, role=?, actif=? WHERE id=?";
                    ps = conn.prepareStatement(sql);
                    ps.setString(1, txtNom.getText().trim());
                    ps.setString(2, txtUsername.getText().trim());
                    ps.setString(3, hashedPassword);
                    ps.setString(4, salt);
                    ps.setString(5, comboRole.getValue());
                    ps.setBoolean(6, comboStatut.getValue().equals("Actif"));
                    ps.setInt(7, selected.getId());
                } else {
                    // Sans hachage
                    sql = "UPDATE utilisateurs SET nom=?, username=?, password=?, role=?, actif=? WHERE id=?";
                    ps = conn.prepareStatement(sql);
                    ps.setString(1, txtNom.getText().trim());
                    ps.setString(2, txtUsername.getText().trim());
                    ps.setString(3, txtPassword.getText());
                    ps.setString(4, comboRole.getValue());
                    ps.setBoolean(5, comboStatut.getValue().equals("Actif"));
                    ps.setInt(6, selected.getId());
                }
            } else {
                // Sans changer le mot de passe
                sql = "UPDATE utilisateurs SET nom=?, username=?, role=?, actif=? WHERE id=?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, txtNom.getText().trim());
                ps.setString(2, txtUsername.getText().trim());
                ps.setString(3, comboRole.getValue());
                ps.setBoolean(4, comboStatut.getValue().equals("Actif"));
                ps.setInt(5, selected.getId());
            }

            ps.executeUpdate();

            showInfo("Succès", "Utilisateur modifié avec succès");
            loadUtilisateurs();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de modifier l'utilisateur");
        }
    }

    private boolean checkSaltColumnExists(Connection conn) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = 'gestion_stocks' " +
                "AND TABLE_NAME = 'utilisateurs' " +
                "AND COLUMN_NAME = 'salt'"
            );
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void supprimer() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Sélection", "Veuillez sélectionner un utilisateur à supprimer");
            return;
        }

        // Vérifier si c'est le dernier admin
        if (selected.getRole().equals("admin") && compterAdmins() <= 1) {
            showWarning("Suppression impossible", 
                "Impossible de supprimer le dernier administrateur du système !");
            return;
        }

        // Confirmation
        if (!confirmerSuppression("l'utilisateur \"" + selected.getNom() + "\"")) {
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "DELETE FROM utilisateurs WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selected.getId());
            ps.executeUpdate();

            showInfo("Succès", "Utilisateur supprimé avec succès");
            loadUtilisateurs();
            viderChamps();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de supprimer l'utilisateur");
        }
    }

    private boolean validerFormulaire(boolean nouveauUtilisateur) {
        StringBuilder erreurs = new StringBuilder();

        if (txtNom.getText().trim().isEmpty()) {
            erreurs.append("• Le nom est obligatoire\n");
        }

        if (txtUsername.getText().trim().isEmpty()) {
            erreurs.append("• Le username est obligatoire\n");
        } else if (txtUsername.getText().trim().length() < 3) {
            erreurs.append("• Le username doit contenir au moins 3 caractères\n");
        }

        if (nouveauUtilisateur && txtPassword.getText().isEmpty()) {
            erreurs.append("• Le mot de passe est obligatoire\n");
        } else if (!txtPassword.getText().isEmpty() && txtPassword.getText().length() < 6) {
            erreurs.append("• Le mot de passe doit contenir au moins 6 caractères\n");
        }

        if (comboRole.getValue() == null) {
            erreurs.append("• Le rôle est obligatoire\n");
        }

        if (comboStatut.getValue() == null) {
            erreurs.append("• Le statut est obligatoire\n");
        }

        if (erreurs.length() > 0) {
            showWarning("Validation", erreurs.toString());
            return false;
        }

        return true;
    }

    private boolean usernameExiste(String username, int idExclure) {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = idExclure == -1 ? 
                "SELECT COUNT(*) FROM utilisateurs WHERE username = ?" :
                "SELECT COUNT(*) FROM utilisateurs WHERE username = ? AND id != ?";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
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

    private int compterAdmins() {
        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM utilisateurs WHERE role = 'admin' AND actif = 1");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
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
        txtUsername.clear();
        txtPassword.clear();
        comboRole.setValue(null);
        comboStatut.setValue(null);
        tableUtilisateurs.getSelectionModel().clearSelection();
    }

    private void updateTotal() {
        if (lblTotal != null) {
            int admins = (int) utilisateursFiltres.stream()
                .filter(u -> u.getRole().equals("admin"))
                .count();
            int magasiniers = utilisateursFiltres.size() - admins;
            lblTotal.setText(String.format("Total: %d utilisateurs (%d admins, %d magasiniers)", 
                utilisateursFiltres.size(), admins, magasiniers));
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

    // Classe interne Utilisateur
    public static class Utilisateur {
        private final IntegerProperty id;
        private final StringProperty nom;
        private final StringProperty username;
        private final StringProperty role;
        private final StringProperty statut;

        public Utilisateur(int id, String nom, String username, String role, boolean actif) {
            this.id = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom);
            this.username = new SimpleStringProperty(username);
            this.role = new SimpleStringProperty(role);
            this.statut = new SimpleStringProperty(actif ? "Actif" : "Inactif");
        }

        public int getId() { return id.get(); }
        public IntegerProperty idProperty() { return id; }

        public String getNom() { return nom.get(); }
        public StringProperty nomProperty() { return nom; }

        public String getUsername() { return username.get(); }
        public StringProperty usernameProperty() { return username; }

        public String getRole() { return role.get(); }
        public StringProperty roleProperty() { return role; }

        public String getStatut() { return statut.get(); }
        public StringProperty statutProperty() { return statut; }
    }
}