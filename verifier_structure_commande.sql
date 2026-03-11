-- Script pour vérifier la structure de la table commande
USE gestion_stocks;

-- Afficher la structure actuelle de la table commande
DESCRIBE commande;

-- Vérifier si les colonnes type, quantite et produit_id existent
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande'
ORDER BY ORDINAL_POSITION;