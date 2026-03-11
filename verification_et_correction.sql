-- Script de vérification et correction de la base de données
USE gestion_stocks;

-- 1. Vérifier si la table utilisateurs existe
SELECT 'Vérification de la table utilisateurs...' AS Message;
SHOW TABLES LIKE 'utilisateurs';

-- 2. Si la table existe, afficher sa structure
SELECT 'Structure de la table utilisateurs:' AS Message;
DESCRIBE utilisateurs;

-- 3. Ajouter la colonne salt si elle n'existe pas
SELECT 'Ajout de la colonne salt si nécessaire...' AS Message;
ALTER TABLE utilisateurs ADD COLUMN IF NOT EXISTS salt VARCHAR(255) AFTER password;

-- 4. Vérifier les utilisateurs existants
SELECT 'Utilisateurs existants:' AS Message;
SELECT id, username, nom_complet, role, actif FROM utilisateurs;

-- 5. Si aucun utilisateur n'existe, en créer
SELECT 'Création des utilisateurs par défaut si nécessaire...' AS Message;

-- Compter les utilisateurs
SET @user_count = (SELECT COUNT(*) FROM utilisateurs);

-- Si aucun utilisateur, créer les comptes par défaut
INSERT INTO utilisateurs (username, password, nom_complet, role, actif)
SELECT 'admin', 'admin123', 'Administrateur', 'admin', 1
WHERE @user_count = 0;

INSERT INTO utilisateurs (username, password, nom_complet, role, actif)
SELECT 'magasinier', 'mag123', 'Magasinier', 'magasinier', 1
WHERE @user_count = 0;

-- 6. Afficher le résultat final
SELECT 'Configuration finale:' AS Message;
SELECT id, username, nom_complet, role, actif, 
       CASE WHEN salt IS NULL THEN 'Non' ELSE 'Oui' END AS 'Mot de passe haché'
FROM utilisateurs;

SELECT 'Vérification terminée!' AS Message;
