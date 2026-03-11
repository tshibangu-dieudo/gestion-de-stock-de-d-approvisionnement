# ❌ Erreur: Table 'mouvements' n'existe pas

## Problème

```
java.sql.SQLSyntaxErrorException: La table 'gestion_stocks.mouvements' n'existe pas
```

Votre base de données `gestion_stocks` ne contient pas la table `mouvements`.

## Solution Rapide

### Option 1: Exécuter le script de création (RECOMMANDÉ)

1. **Ouvrir MySQL Workbench** ou votre client MySQL
2. **Se connecter** à votre serveur MySQL
3. **Exécuter le fichier** `creer_table_mouvements.sql` que je viens de créer

OU copier-coller ce code SQL:

```sql
USE gestion_stocks;

CREATE TABLE IF NOT EXISTS mouvements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produit_id INT NOT NULL,
    type ENUM('ENTREE', 'SORTIE') NOT NULL,
    quantite INT NOT NULL,
    date_mouvement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reference VARCHAR(100),
    utilisateur_id INT,
    FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE CASCADE,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE SET NULL,
    INDEX idx_produit (produit_id),
    INDEX idx_type (type),
    INDEX idx_date (date_mouvement)
) ENGINE=InnoDB;
```

### Option 2: Recréer toute la base de données

Si vous voulez repartir de zéro avec toutes les tables et données de test:

1. **Ouvrir** le fichier `database_schema.sql`
2. **Exécuter** tout le contenu dans MySQL Workbench
3. Cela créera:
   - Toutes les tables (categorie, produits, fournisseur, utilisateurs, mouvements, commande, ligne_commande)
   - Les données de test
   - Les vues et procédures stockées

## Vérification

Après avoir exécuté le script, vérifiez que la table existe:

```sql
USE gestion_stocks;

-- Vérifier que la table existe
SHOW TABLES;

-- Voir la structure de la table
DESCRIBE mouvements;

-- Compter les enregistrements
SELECT COUNT(*) FROM mouvements;
```

## Structure de la Table mouvements

| Colonne | Type | Description |
|---------|------|-------------|
| id | INT | Identifiant unique (auto-incrémenté) |
| produit_id | INT | Référence au produit (clé étrangère) |
| type | ENUM | Type de mouvement: 'ENTREE' ou 'SORTIE' |
| quantite | INT | Quantité du mouvement |
| date_mouvement | TIMESTAMP | Date et heure du mouvement |
| reference | VARCHAR(100) | Référence optionnelle (ex: numéro commande) |
| utilisateur_id | INT | Utilisateur qui a créé le mouvement (optionnel) |

## Pourquoi cette table est importante?

La table `mouvements` est essentielle pour:
- ✅ Tracer tous les changements de stock
- ✅ Historique complet des entrées/sorties
- ✅ Audit et contrôle
- ✅ Rapports et statistiques
- ✅ Vérification de la cohérence du stock

## Après la Création

Une fois la table créée:

1. **Relancer l'application** JavaFX
2. **Se connecter** avec admin/admin123
3. **Tester la page Mouvements:**
   - Le tableau devrait s'afficher (vide au début)
   - Le formulaire devrait être fonctionnel
   - Vous pouvez ajouter des mouvements

4. **Tester l'ajout de produit:**
   - Aller dans Produit
   - Ajouter un nouveau produit avec quantité > 0
   - Un mouvement ENTREE sera créé automatiquement
   - Vérifier dans la page Mouvements

## Commandes MySQL Utiles

```sql
-- Voir toutes les tables de la base
USE gestion_stocks;
SHOW TABLES;

-- Voir la structure d'une table
DESCRIBE mouvements;

-- Voir tous les mouvements
SELECT m.*, p.nom AS produit_nom 
FROM mouvements m 
LEFT JOIN produits p ON m.produit_id = p.id 
ORDER BY m.date_mouvement DESC;

-- Compter les mouvements par type
SELECT type, COUNT(*) AS nombre 
FROM mouvements 
GROUP BY type;

-- Voir les mouvements d'un produit spécifique
SELECT * FROM mouvements WHERE produit_id = 1;
```

## En Cas de Problème

Si après avoir créé la table, vous avez toujours des erreurs:

1. **Vérifier la connexion à la base:**
   - Fichier: `src/main/java/com/example/examens/util/DBUtil.java`
   - URL: `jdbc:mysql://localhost:3306/gestion_stocks`
   - Username et password corrects

2. **Vérifier que la base existe:**
   ```sql
   SHOW DATABASES LIKE 'gestion_stocks';
   ```

3. **Vérifier les privilèges:**
   ```sql
   SHOW GRANTS FOR 'votre_utilisateur'@'localhost';
   ```

4. **Recréer la base complète:**
   - Exécuter `database_schema.sql` en entier
   - Cela supprimera et recréera tout

## Résumé

🔴 **Problème:** Table mouvements manquante
🟢 **Solution:** Exécuter `creer_table_mouvements.sql`
✅ **Résultat:** Application fonctionnelle avec gestion complète des mouvements
