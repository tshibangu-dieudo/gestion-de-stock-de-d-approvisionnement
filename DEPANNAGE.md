# Guide de dépannage

## Problème 1 : "Impossible de charger l'écran fxml/..."

### Cause
Les fichiers FXML n'étaient pas complets ou mal formatés.

### Solution
✅ Les fichiers FXML ont été recréés :
- `Fournisseur.fxml` - Complet avec recherche et validation
- `Stock.fxml` - Complet avec alertes et export
- `Mouvement.fxml` - Complet avec recherche et export

### Vérification
```bash
# Recompiler le projet
mvn clean install

# Lancer l'application
mvn javafx:run
```

## Problème 2 : "Column 'salt' not found"

### Cause
La colonne `salt` n'existe pas dans la table `utilisateurs`.

### Solution 1 : Ajouter la colonne (Recommandé)
```bash
mysql -u root -p < migration_add_salt.sql
```

Ou manuellement :
```sql
USE gestion_stocks;
ALTER TABLE utilisateurs ADD COLUMN salt VARCHAR(255) AFTER password;
```

### Solution 2 : Vérifier et corriger la base
```bash
mysql -u root -p < verification_et_correction.sql
```

### Solution 3 : Recréer la base (si pas de données importantes)
```bash
mysql -u root -p -e "DROP DATABASE IF EXISTS gestion_stocks;"
mysql -u root -p < database_schema.sql
```

## Problème 3 : Login ne vérifie pas dans la table utilisateurs

### Cause
Possible confusion avec le nom de la table.

### Vérification
```sql
USE gestion_stocks;
SHOW TABLES;
DESCRIBE utilisateurs;
SELECT * FROM utilisateurs;
```

### Solution
Le LoginController utilise bien la table `utilisateurs`. Si le problème persiste :

1. Vérifier que la base de données `gestion_stocks` existe
2. Vérifier que la table `utilisateurs` existe
3. Vérifier qu'il y a des utilisateurs dans la table

```sql
-- Créer des utilisateurs de test
USE gestion_stocks;

INSERT INTO utilisateurs (username, password, nom_complet, role, actif) 
VALUES ('admin', 'admin123', 'Administrateur', 'admin', 1);

INSERT INTO utilisateurs (username, password, nom_complet, role, actif) 
VALUES ('magasinier', 'mag123', 'Magasinier', 'magasinier', 1);
```

## Problème 4 : Erreur de compilation

### Vérifier les diagnostics
Les problèmes suivants ont été corrigés :
- ✅ Import ZXing corrigé : `com.google.zxing.oned.EAN13Writer`
- ✅ Ambiguïté Cell résolue : `org.apache.poi.ss.usermodel.Cell`
- ✅ Imports inutilisés supprimés

### Recompiler
```bash
mvn clean compile
```

## Problème 5 : L'application ne démarre pas

### Vérifications
1. Java 21 installé ?
```bash
java -version
```

2. Maven installé ?
```bash
mvn -version
```

3. MySQL démarré ?
```bash
# Windows
net start MySQL80

# Linux/Mac
sudo systemctl start mysql
```

4. Base de données créée ?
```bash
mysql -u root -p -e "SHOW DATABASES LIKE 'gestion_stocks';"
```

### Solution complète
```bash
# 1. Nettoyer
mvn clean

# 2. Créer/Vérifier la base de données
mysql -u root -p < verification_et_correction.sql

# 3. Compiler
mvn compile

# 4. Lancer
mvn javafx:run
```

## Problème 6 : Erreur "Access denied for user"

### Solution
Modifier `src/main/java/com/example/examens/util/DBUtil.java` :

```java
private static final String URL = "jdbc:mysql://localhost:3306/gestion_stocks?useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "votre_mot_de_passe";
```

## Checklist de vérification complète

### Base de données
- [ ] MySQL démarré
- [ ] Base `gestion_stocks` existe
- [ ] Table `utilisateurs` existe
- [ ] Colonne `salt` existe (optionnel mais recommandé)
- [ ] Utilisateurs de test créés
- [ ] Connexion dans DBUtil.java correcte

### Fichiers FXML
- [ ] Fournisseur.fxml existe et est complet
- [ ] Stock.fxml existe et est complet
- [ ] Mouvement.fxml existe et est complet
- [ ] Tous les autres FXML existent

### Compilation
- [ ] Aucune erreur de compilation
- [ ] Aucun warning critique
- [ ] Toutes les dépendances Maven téléchargées

### Test de connexion
```bash
# Tester la connexion à la base
mysql -u root -p gestion_stocks -e "SELECT COUNT(*) FROM utilisateurs;"
```

## Commandes utiles

### Réinitialisation complète
```bash
# 1. Supprimer la base
mysql -u root -p -e "DROP DATABASE IF EXISTS gestion_stocks;"

# 2. Recréer la base
mysql -u root -p < database_schema.sql

# 3. Nettoyer Maven
mvn clean

# 4. Recompiler
mvn clean install

# 5. Lancer
mvn javafx:run
```

### Vérification rapide
```bash
# Vérifier la base
mysql -u root -p < verification_et_correction.sql

# Compiler et lancer
mvn clean javafx:run
```

### Logs détaillés
```bash
# Lancer avec logs
mvn javafx:run > app.log 2>&1

# Voir les logs
cat app.log
```

## Support

Si les problèmes persistent :

1. Vérifier les logs dans la console
2. Vérifier que tous les fichiers FXML sont présents
3. Vérifier la structure de la base de données
4. Recompiler complètement le projet

## Comptes de test

Après avoir exécuté `database_schema.sql` ou `verification_et_correction.sql` :

```
Admin:
- Username: admin
- Password: admin123

Magasinier:
- Username: magasinier
- Password: mag123
```

Ces comptes fonctionnent avec ou sans la colonne `salt`.
