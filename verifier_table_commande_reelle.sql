-- Script pour vérifier la structure réelle de la table commande
USE gestion_stocks;

-- Afficher la structure complète de la table commande
DESCRIBE commande;

-- Afficher toutes les colonnes avec leurs détails
SELECT 
    COLUMN_NAME as 'Nom Colonne',
    DATA_TYPE as 'Type',
    IS_NULLABLE as 'Nullable',
    COLUMN_DEFAULT as 'Défaut',
    COLUMN_KEY as 'Clé'
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande'
ORDER BY ORDINAL_POSITION;

-- Vérifier si la table existe
SELECT 
    TABLE_NAME as 'Table',
    ENGINE as 'Moteur',
    TABLE_ROWS as 'Lignes'
FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande';

-- Afficher quelques exemples de données si la table contient des données
SELECT * FROM commande LIMIT 5;