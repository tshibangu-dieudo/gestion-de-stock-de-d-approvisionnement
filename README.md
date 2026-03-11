# Système de Gestion de Stock - EXAMENS

Application JavaFX de gestion de stock avec interface graphique moderne et base de données MySQL.

## 🚀 Fonctionnalités

### Côté Administrateur
- ✅ Gestion des catégories (CRUD)
- ✅ Gestion des produits (CRUD avec codes-barres)
- ✅ Gestion des fournisseurs (CRUD)
- ✅ Gestion des commandes
- ✅ Gestion des mouvements de stock
- ✅ Gestion des utilisateurs
- ✅ Consultation du stock
- ✅ Export Excel et PDF
- ✅ Génération de codes-barres

### Côté Magasinier
- ✅ Consultation du stock en temps réel
- ✅ Recherche de produits
- ✅ Alertes pour produits sous le seuil
- ✅ Ajout de mouvements (entrées/sorties)
- ✅ Historique des mouvements
- ✅ Validation automatique du stock disponible

## 📋 Prérequis

- Java 21 ou supérieur
- Maven 3.8+
- MySQL 8.0+
- JavaFX 21

## 🔧 Installation

### 1. Cloner le projet
```bash
git clone <url-du-projet>
cd EXAMENS
```

### 2. Configurer la base de données

#### Créer la base de données
```bash
mysql -u root -p < database_schema.sql
```

#### Modifier les paramètres de connexion
Éditer le fichier `src/main/java/com/example/examens/util/DBUtil.java` :
```java
private static final String URL = "jdbc:mysql://localhost:3306/gestion_stocks";
private static final String USER = "root";
private static final String PASSWORD = "votre_mot_de_passe";
```

### 3. Compiler le projet
```bash
mvn clean install
```

### 4. Lancer l'application
```bash
mvn javafx:run
```

## 👥 Comptes de test

### Administrateur
- Username: `admin`
- Password: `admin123`

### Magasinier
- Username: `magasinier`
- Password: `mag123`

⚠️ **IMPORTANT**: Changez ces mots de passe en production !

## 📁 Structure du projet

```
EXAMENS/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/examens/
│   │   │       ├── app/           # Point d'entrée
│   │   │       ├── controller/    # Contrôleurs JavaFX
│   │   │       ├── dao/           # Accès aux données
│   │   │       ├── model/         # Modèles de données
│   │   │       ├── service/       # Logique métier
│   │   │       └── util/          # Utilitaires
│   │   └── resources/
│   │       ├── css/               # Feuilles de style
│   │       └── fxml/              # Interfaces graphiques
├── database_schema.sql            # Script de création de la BDD
├── pom.xml                        # Configuration Maven
└── README.md
```

## 🗄️ Schéma de la base de données

### Tables principales
- `categories` - Catégories de produits
- `produits` - Produits avec stock
- `fournisseurs` - Fournisseurs
- `utilisateurs` - Comptes utilisateurs
- `mouvements` - Historique des mouvements de stock
- `commandes` - Commandes fournisseurs
- `lignes_commande` - Détails des commandes

### Vues
- `v_produits_alerte` - Produits en alerte de stock
- `v_stats_mouvements` - Statistiques des mouvements

## 🔐 Sécurité

### Recommandations pour la production

1. **Mots de passe**
   - Utiliser `PasswordUtil` pour hacher les mots de passe
   - Ne jamais stocker les mots de passe en clair
   - Implémenter une politique de mots de passe forts

2. **Base de données**
   - Créer un utilisateur MySQL dédié avec privilèges limités
   - Utiliser des connexions SSL
   - Sauvegarder régulièrement

3. **Application**
   - Valider toutes les entrées utilisateur
   - Implémenter des logs d'audit
   - Gérer les sessions utilisateur

## 📊 Fonctionnalités avancées

### Alertes de stock
- Notification automatique quand un produit atteint son seuil d'alerte
- Coloration rouge dans le tableau pour les produits en alerte
- Bouton dédié pour afficher tous les produits en alerte

### Validation des mouvements
- Vérification automatique du stock disponible pour les sorties
- Mise à jour en temps réel du stock
- Historique complet des mouvements

### Recherche
- Recherche en temps réel dans le stock
- Filtrage par nom, description ou code-barre

## 🛠️ Technologies utilisées

- **JavaFX 21** - Interface graphique
- **MySQL 8** - Base de données
- **Maven** - Gestion des dépendances
- **Apache POI** - Export Excel
- **OpenPDF** - Génération PDF
- **ZXing** - Codes-barres

## 📝 TODO / Améliorations futures

- [ ] Implémenter le hachage des mots de passe en production
- [ ] Ajouter l'export PDF côté magasinier
- [ ] Implémenter les statistiques et rapports
- [ ] Ajouter la gestion des sessions utilisateur
- [ ] Implémenter les logs d'audit
- [ ] Ajouter la sauvegarde/restauration de la BDD
- [ ] Créer des tests unitaires
- [ ] Ajouter la gestion des droits granulaires
- [ ] Implémenter la notification par email pour les alertes
- [ ] Ajouter un tableau de bord avec graphiques

## 🐛 Résolution de problèmes

### Erreur de connexion à la base de données
- Vérifier que MySQL est démarré
- Vérifier les identifiants dans `DBUtil.java`
- Vérifier que la base `gestion_stocks` existe

### Erreur JavaFX
- Vérifier que Java 21 est installé
- Vérifier que les modules JavaFX sont correctement configurés

### Erreur Maven
- Nettoyer le projet : `mvn clean`
- Mettre à jour les dépendances : `mvn clean install -U`

## 📧 Support

Pour toute question ou problème, contactez l'équipe de développement.

## 📄 Licence

Ce projet est développé dans le cadre d'un examen académique.
