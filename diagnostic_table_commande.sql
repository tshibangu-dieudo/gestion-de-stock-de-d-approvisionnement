-- Script de diagnostic pour découvrir la structure exacte de votre table commande
USE gestion_stocks;

-- 1. Vérifier si la table commande existe
SELECT 'VERIFICATION EXISTENCE TABLE' as 'ETAPE';
SELECT 
    TABLE_NAME as 'Nom Table',
    ENGINE as 'Moteur',
    TABLE_ROWS as 'Nb Lignes',
    CREATE_TIME as 'Date Création'
FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande';

-- 2. Afficher TOUTES les colonnes de la table commande
SELECT 'STRUCTURE COMPLETE TABLE COMMANDE' as 'ETAPE';
SELECT 
    ORDINAL_POSITION as 'Position',
    COLUMN_NAME as 'Nom Colonne',
    DATA_TYPE as 'Type',
    IS_NULLABLE as 'Nullable',
    COLUMN_DEFAULT as 'Valeur Défaut',
    COLUMN_KEY as 'Clé',
    EXTRA as 'Extra'
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande'
ORDER BY ORDINAL_POSITION;

-- 3. Afficher la structure avec DESCRIBE
SELECT 'DESCRIBE COMMANDE' as 'ETAPE';
DESCRIBE commande;

-- 4. Afficher quelques exemples de données (si la table contient des données)
SELECT 'EXEMPLES DE DONNEES' as 'ETAPE';
SELECT * FROM commande LIMIT 3;

-- 5. Compter le nombre total d'enregistrements
SELECT 'NOMBRE TOTAL ENREGISTREMENTS' as 'ETAPE';
SELECT COUNT(*) as 'Total Commandes' FROM commande;

-- 6. Vérifier les clés étrangères
SELECT 'CLES ETRANGERES' as 'ETAPE';
SELECT 
    CONSTRAINT_NAME as 'Nom Contrainte',
    COLUMN_NAME as 'Colonne',
    REFERENCED_TABLE_NAME as 'Table Référencée',
    REFERENCED_COLUMN_NAME as 'Colonne Référencée'
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande'
  AND REFERENCED_TABLE_NAME IS NOT NULL;