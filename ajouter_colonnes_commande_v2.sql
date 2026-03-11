-- Script pour ajouter les colonnes type, quantite et produit_id à la table commande
-- Date: 2024

USE gestion_stocks;

-- Vérifier et ajouter la colonne type si elle n'existe pas
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande' 
  AND COLUMN_NAME = 'type';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE commande ADD COLUMN type VARCHAR(50) DEFAULT ''COMMANDE''', 
    'SELECT ''Colonne type existe déjà'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Vérifier et ajouter la colonne quantite si elle n'existe pas
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande' 
  AND COLUMN_NAME = 'quantite';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE commande ADD COLUMN quantite INT DEFAULT 0', 
    'SELECT ''Colonne quantite existe déjà'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Vérifier et ajouter la colonne produit_id si elle n'existe pas
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande' 
  AND COLUMN_NAME = 'produit_id';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE commande ADD COLUMN produit_id INT', 
    'SELECT ''Colonne produit_id existe déjà'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Ajouter la clé étrangère pour produit_id si elle n'existe pas
SET @fk_exists = 0;
SELECT COUNT(*) INTO @fk_exists 
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande' 
  AND COLUMN_NAME = 'produit_id'
  AND REFERENCED_TABLE_NAME = 'produits';

SET @sql = IF(@fk_exists = 0, 
    'ALTER TABLE commande ADD CONSTRAINT fk_commande_produit FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE SET NULL', 
    'SELECT ''Clé étrangère existe déjà'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Afficher la structure mise à jour
DESCRIBE commande;

SELECT 'Vérification et mise à jour terminées!' AS Message;