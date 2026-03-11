# Fonctionnalité Historique des Commandes

## Résumé
Ajout d'un bouton "Historique" dans le dashboard administrateur qui affiche l'historique des mouvements avec les informations suivantes:
- ID auto-incrémenté (depuis la table mouvement)
- Nom du produit (depuis la table produits)
- Type (ENTREE ou SORTIE depuis mouvement.type)
- Quantité (depuis mouvement.quantite)
- Date (depuis mouvement.date_mouvement)

## Fichiers créés

### 1. Modèle: `Historique.java`
**Chemin**: `src/main/java/com/example/examens/model/Historique.java`

Classe modèle avec les propriétés:
- `id` (IntegerProperty) - ID auto-incrémenté
- `produitNom` (StringProperty) - Nom du produit
- `type` (StringProperty) - Type de mouvement (ENTREE/SORTIE)
- `quantite` (IntegerProperty) - Quantité
- `date` (ObjectProperty<LocalDate>) - Date du mouvement

### 2. Contrôleur: `HistoriqueController.java`
**Chemin**: `src/main/java/com/example/examens/controller/HistoriqueController.java`

Fonctionnalités:
- Chargement automatique de l'historique au démarrage
- Recherche en temps réel (produit, type, quantité)
- Bouton "Actualiser" pour recharger les données
- Tri par date décroissante (plus récent en premier)

Requête SQL utilisée:
```sql
SELECT m.id, p.nom as produit_nom, m.type, 
       m.quantite, m.date_mouvement as date 
FROM mouvement m 
JOIN produits p ON m.produit_id = p.id 
ORDER BY m.date_mouvement DESC, m.id DESC
```

### 3. Interface: `Historique.fxml`
**Chemin**: `src/main/resources/fxml/Historique.fxml`

Composants:
- Titre avec icône 📜
- Barre de recherche avec TextField
- Bouton "Actualiser" 🔄
- TableView avec 5 colonnes:
  - ID (80px)
  - Produit (250px)
  - Type (150px) - Affiche ENTREE ou SORTIE
  - Quantité (120px)
  - Date (150px)

### 4. Dashboard mis à jour
**Fichiers modifiés**:
- `src/main/resources/fxml/dashboard.fxml` - Ajout du bouton "📜 Historique"
- `src/main/java/com/example/examens/controller/DashboardController.java` - Ajout du handler pour le bouton

## Utilisation

1. **Accès**: Connectez-vous en tant qu'administrateur
2. **Navigation**: Cliquez sur le bouton "📜 Historique" dans le menu latéral
3. **Recherche**: Tapez dans le champ de recherche pour filtrer les résultats
4. **Actualisation**: Cliquez sur "🔄 Actualiser" pour recharger les données

## Structure de la base de données utilisée

### Table `mouvement`
```sql
CREATE TABLE mouvement (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produit_id INT NOT NULL,
    type ENUM('ENTREE', 'SORTIE') NOT NULL,
    quantite INT NOT NULL,
    date_mouvement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reference VARCHAR(100),
    utilisateur_id INT,
    FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE CASCADE
);
```

### Table `produits`
```sql
CREATE TABLE produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    ...
);
```

## Notes importantes

- Les IDs affichés sont ceux de la table `mouvement` (auto-incrémentés)
- Le type affiche "ENTREE" ou "SORTIE" selon le mouvement
- La recherche fonctionne sur le nom du produit, le type et la quantité
- Les données sont triées par date décroissante (plus récentes en premier)
- Gestion des erreurs avec messages d'alerte en cas de problème de connexion
- Utilise la table `mouvement` (singulier) - assurez-vous que votre base de données utilise ce nom

## Compilation

Tous les fichiers compilent sans erreur:
✅ `Historique.java`
✅ `HistoriqueController.java`
✅ `DashboardController.java`
