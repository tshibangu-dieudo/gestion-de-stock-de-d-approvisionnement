# Correction du problème de date_commande

## Problème identifié
L'erreur "la date qui n'a pas la valeur par défaut" indique que :
- La colonne `date_commande` existe dans votre table `commande`
- Elle est définie comme `NOT NULL` (obligatoire)
- Elle n'a pas de valeur par défaut définie
- Le code ne fournissait pas de valeur explicite

## Solution appliquée

### 1. Modification du CommandeController
**Fichier**: `src/main/java/com/example/examens/controller/CommandeController.java`

**Changement** : Ajout de la date explicite dans la requête SQL

**Avant** :
```java
"INSERT INTO commande (fournisseur_id) VALUES (?)"
```

**Après** :
```java
"INSERT INTO commande (fournisseur_id, date_commande) VALUES (?, CURDATE())"
```

**Code complet** :
```java
private void validerCommande() {
    Fournisseur f = comboFournisseur.getSelectionModel().getSelectedItem();
    if (f == null || lignes.isEmpty()) {
        showAlert("Erreur", "Sélectionnez un fournisseur et ajoutez au moins un produit !");
        return;
    }

    try (Connection conn = DBUtil.getConnection()) {
        conn.setAutoCommit(false);

        // Insérer la commande en fournissant une date explicite
        PreparedStatement psCommande = conn.prepareStatement(
                "INSERT INTO commande (fournisseur_id, date_commande) VALUES (?, CURDATE())"
        );
        psCommande.setInt(1, f.getId());
        psCommande.executeUpdate();

        conn.commit();
        showAlert("Succès", "Commande enregistrée !");
        viderLignes();
        comboFournisseur.getSelectionModel().clearSelection();

    } catch (Exception e) {
        e.printStackTrace();
        showAlert("Erreur", "Impossible d'enregistrer la commande : " + e.getMessage());
    }
}
```

### 2. Script SQL de correction (optionnel)
**Fichier**: `corriger_date_commande.sql`

Ce script ajoute une valeur par défaut à la colonne `date_commande` pour éviter le problème à l'avenir :

```sql
-- Modifier la colonne pour avoir une valeur par défaut
ALTER TABLE commande 
MODIFY COLUMN date_commande DATE DEFAULT (CURDATE());
```

## Fonctionnement

### Ce qui est maintenant enregistré
- **ID** : Auto-incrémenté
- **fournisseur_id** : ID du fournisseur sélectionné
- **date_commande** : Date actuelle (CURDATE())
- **Autres colonnes** : Valeurs par défaut de la base de données

### Fonction CURDATE()
- `CURDATE()` retourne la date actuelle au format YYYY-MM-DD
- Exemple : si vous validez une commande le 26 février 2024, `date_commande` sera `2024-02-26`

## Test de la solution

1. **Connectez-vous** en tant qu'administrateur
2. **Allez dans "Commandes"**
3. **Sélectionnez un fournisseur**
4. **Ajoutez des produits**
5. **Cliquez sur "Valider Commande"**
6. **Résultat attendu** : "Commande enregistrée !" sans erreur

## Vérification dans la base de données

Après avoir validé une commande, vous pouvez vérifier dans votre base de données :

```sql
SELECT * FROM commande ORDER BY id DESC LIMIT 5;
```

Vous devriez voir :
- Un nouvel enregistrement avec un ID auto-incrémenté
- Le `fournisseur_id` correspondant au fournisseur sélectionné
- La `date_commande` avec la date d'aujourd'hui

## Historique des commandes

Maintenant que les commandes sont enregistrées avec une date, l'historique peut potentiellement afficher ces informations si le HistoriqueController est configuré pour lire depuis la table `commande`.

## Avantages de cette solution

1. **Fonctionne immédiatement** : Résout l'erreur de date manquante
2. **Date automatique** : Utilise la date actuelle automatiquement
3. **Compatible** : Fonctionne avec la structure existante de votre table
4. **Traçabilité** : Permet de savoir quand chaque commande a été créée

## Résumé

✅ **Problème résolu** : La colonne `date_commande` reçoit maintenant une valeur
✅ **Date automatique** : Utilise `CURDATE()` pour la date actuelle
✅ **Code propre** : Solution simple et efficace
✅ **Prêt pour test** : Le bouton "Valider Commande" devrait maintenant fonctionner

## Prochaine étape

Testez maintenant le bouton "Valider Commande". Il devrait afficher "Commande enregistrée !" sans aucune erreur.