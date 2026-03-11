# Diagnostic du problème de table commande

## Problème persistant
L'erreur "date_commande inconnue" indique que votre table `commande` n'a pas la structure attendue.

## Actions de diagnostic

### 1. Script SQL de diagnostic créé
**Fichier**: `diagnostic_table_commande.sql`

**Utilisation** :
1. Ouvrez votre client MySQL (phpMyAdmin, MySQL Workbench, etc.)
2. Exécutez ce script dans votre base de données `gestion_stocks`
3. Il affichera :
   - Si la table `commande` existe
   - Toutes les colonnes avec leurs types
   - Des exemples de données
   - Les clés étrangères

### 2. Code modifié pour diagnostic
**Fichier**: `CommandeController.java`

**Changements** :
- Retour à la version ultra-minimale : `INSERT INTO commande (fournisseur_id) VALUES (?)`
- Ajout d'un message d'erreur détaillé dans la console
- Affichage de l'erreur exacte à l'utilisateur

## Structures possibles de votre table commande

### Possibilité 1 : Structure minimale
```sql
CREATE TABLE commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id INT NOT NULL
);
```

### Possibilité 2 : Structure avec date_creation au lieu de date_commande
```sql
CREATE TABLE commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id INT NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Possibilité 3 : Structure complète (comme dans le schéma)
```sql
CREATE TABLE commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id INT NOT NULL,
    date_commande DATE NOT NULL,
    statut ENUM('EN_ATTENTE', 'VALIDEE', 'RECUE', 'ANNULEE') DEFAULT 'EN_ATTENTE',
    description TEXT,
    montant_total DECIMAL(10, 2) DEFAULT 0.00,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Instructions de diagnostic

### Étape 1 : Exécuter le diagnostic SQL
1. Connectez-vous à votre base de données MySQL
2. Sélectionnez la base `gestion_stocks`
3. Exécutez le script `diagnostic_table_commande.sql`
4. Notez la structure exacte affichée

### Étape 2 : Tester le code actuel
1. Testez le bouton "Valider Commande"
2. Si erreur, regardez dans la console Java pour le message détaillé
3. Notez l'erreur exacte

### Étape 3 : Solutions selon le diagnostic

#### Si la table n'existe pas du tout :
```sql
CREATE TABLE commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id INT NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### Si la table existe mais avec des colonnes différentes :
Modifiez le CommandeController selon la structure réelle.

#### Si la colonne s'appelle `date_creation` au lieu de `date_commande` :
```java
"INSERT INTO commande (fournisseur_id, date_creation) VALUES (?, NOW())"
```

## Messages d'erreur possibles et solutions

### "Table 'commande' doesn't exist"
**Solution** : Créer la table avec le script SQL ci-dessus

### "Column 'date_commande' doesn't exist"
**Solution** : Utiliser le nom de colonne correct ou ajouter la colonne

### "Field 'date_commande' doesn't have a default value"
**Solution** : Fournir une valeur explicite ou ajouter une valeur par défaut

### "Cannot add or update a child row: a foreign key constraint fails"
**Solution** : Vérifier que le fournisseur_id existe dans la table fournisseur

## Prochaines étapes

1. **Exécutez le diagnostic SQL** pour connaître la structure exacte
2. **Testez le code actuel** pour voir l'erreur précise
3. **Partagez les résultats** pour une solution adaptée à votre structure

## Code de test temporaire

Si vous voulez tester sans la table commande, vous pouvez temporairement modifier la méthode pour juste afficher un message :

```java
private void validerCommande() {
    Fournisseur f = comboFournisseur.getSelectionModel().getSelectedItem();
    if (f == null || lignes.isEmpty()) {
        showAlert("Erreur", "Sélectionnez un fournisseur et ajoutez au moins un produit !");
        return;
    }
    
    // Test temporaire sans base de données
    showAlert("Test", "Commande pour " + f.getNom() + " avec " + lignes.size() + " produits");
    viderLignes();
    comboFournisseur.getSelectionModel().clearSelection();
}
```