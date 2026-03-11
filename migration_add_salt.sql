-- Script de migration pour ajouter la colonne salt
-- À exécuter sur la base de données existante

USE gestion_stocks;

-- Ajouter la colonne salt si elle n'existe pas
ALTER TABLE utilisateurs 
ADD COLUMN IF NOT EXISTS salt VARCHAR(255) AFTER password;

-- Vérifier que la colonne a été ajoutée
DESCRIBE utilisateurs;

-- Message de confirmation
SELECT 'Colonne salt ajoutée avec succès!' AS Message;
