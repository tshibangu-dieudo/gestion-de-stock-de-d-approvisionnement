-- Script pour corriger le problème de la colonne date_commande
-- Ajoute une valeur par défaut à la colonne date_commande

USE gestion_stocks;

-- Option 1: Modifier la colonne pour avoir une valeur par défaut
ALTER TABLE commande 
MODIFY COLUMN date_commande DATE DEFAULT (CURDATE());

-- Option 2: Si l'option 1 ne fonctionne pas, essayer cette syntaxe
-- ALTER TABLE commande 
-- ALTER COLUMN date_commande SET DEFAULT (CURDATE());

-- Vérifier la structure mise à jour
DESCRIBE commande;

-- Afficher les détails de la colonne date_commande
SELECT 
    COLUMN_NAME as 'Nom Colonne',
    DATA_TYPE as 'Type',
    IS_NULLABLE as 'Nullable',
    COLUMN_DEFAULT as 'Valeur Défaut'
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME = 'commande'
  AND COLUMN_NAME = 'date_commande';

SELECT 'Correction appliquée!' AS Message;