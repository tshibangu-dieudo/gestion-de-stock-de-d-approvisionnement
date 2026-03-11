# Guide de démarrage rapide - Gestion de Stock

## 🚀 Installation en 5 minutes

### Étape 1 : Vérifier les prérequis
```bash
# Vérifier Java
java -version
# Doit afficher Java 21 ou supérieur

# Vérifier Maven
mvn -version

# Vérifier MySQL
mysql --version
```

### Étape 2 : Créer la base de données
```bash
# Se connecter à MySQL
mysql -u root -p

# Exécuter le script
source database_schema.sql

# Ou en une ligne
mysql -u root -p < database_schema.sql
```

### Étape 3 : Configurer la connexion
Éditer `src/main/java/com/example/examens/util/DBUtil.java` :
```java
private static final String PASSWORD = "votre_mot_de_passe_mysql";
```

### Étape 4 : Lancer l'application
```bash
mvn clean javafx:run
```

## 🎯 Premier test

### Se connecter comme administrateur
1. Username: `admin`
2. Password: `admin123`
3. Cliquer sur "Connexion"

### Se connecter comme magasinier
1. Username: `magasinier`
2. Password: `mag123`
3. Cliquer sur "Connexion"

## 📋 Fonctionnalités à tester

### Côté Magasinier

#### 1. Consulter le stock
- Cliquer sur "📦 Stock"
- Utiliser la barre de recherche
- Cliquer sur "⚠️ Alertes" pour voir les produits en alerte

#### 2. Ajouter un mouvement
- Cliquer sur "📊 Mouvements"
- Sélectionner un produit
- Choisir le type (ENTREE ou SORTIE)
- Saisir la quantité
- Cliquer sur "➕ Ajouter"

#### 3. Tester la validation
- Essayer de faire une sortie avec une quantité supérieure au stock
- Le système doit afficher une erreur

## 🐛 Problèmes courants

### Erreur : "Access denied for user"
**Solution** : Vérifier le mot de passe dans `DBUtil.java`

### Erreur : "Unknown database 'gestion_stocks'"
**Solution** : Exécuter le script `database_schema.sql`

### Erreur : "JavaFX runtime components are missing"
**Solution** : Utiliser `mvn javafx:run` au lieu de `mvn exec:java`

### L'application ne démarre pas
**Solution** : 
```bash
mvn clean install
mvn javafx:run
```

## 📊 Données de test

Le script SQL crée automatiquement :
- 4 catégories
- 3 fournisseurs
- 3 utilisateurs
- 8 produits
- 10 mouvements de stock

## 🔧 Commandes utiles

### Nettoyer et recompiler
```bash
mvn clean install
```

### Lancer sans recompiler
```bash
mvn javafx:run
```

### Voir les logs
```bash
mvn javafx:run > app.log 2>&1
```

### Réinitialiser la base de données
```bash
mysql -u root -p -e "DROP DATABASE IF EXISTS gestion_stocks;"
mysql -u root -p < database_schema.sql
```

## 📝 Prochaines étapes

1. ✅ Tester toutes les fonctionnalités
2. ✅ Changer les mots de passe par défaut
3. ✅ Ajouter vos propres produits
4. ✅ Configurer les seuils d'alerte
5. ✅ Tester les exports (si implémentés)

## 💡 Astuces

### Raccourcis utiles
- `Ctrl+C` dans le terminal pour arrêter l'application
- Actualiser les tableaux avec le bouton "🔄 Actualiser"

### Bonnes pratiques
- Toujours vérifier le stock avant une sortie
- Utiliser des références claires pour les mouvements
- Consulter régulièrement les alertes de stock

### Personnalisation
- Modifier les CSS dans `src/main/resources/css/`
- Modifier les FXML dans `src/main/resources/fxml/`
- Ajouter des colonnes dans les tableaux

## 📞 Besoin d'aide ?

Consultez :
- `README.md` - Documentation complète
- `AMELIORATIONS.md` - Plan d'amélioration
- `database_schema.sql` - Structure de la base

## ✅ Checklist de vérification

Avant de considérer l'installation réussie :

- [ ] Java 21+ installé
- [ ] Maven installé
- [ ] MySQL installé et démarré
- [ ] Base de données créée
- [ ] Connexion configurée dans DBUtil.java
- [ ] Application compile sans erreur
- [ ] Application démarre
- [ ] Connexion admin fonctionne
- [ ] Connexion magasinier fonctionne
- [ ] Consultation du stock fonctionne
- [ ] Ajout de mouvement fonctionne

Si tous les points sont cochés, l'installation est réussie ! 🎉
