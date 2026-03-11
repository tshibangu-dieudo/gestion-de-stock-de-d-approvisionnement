-- Script pour vérifier et corriger la structure de la base de données pour l'historique
-- Date: 2024

USE gestion_stocks;

-- Vérifier si la table mouvement existe (singulier)
-- Si elle n'existe pas, la créer à partir de mouvements (pluriel)

-- Option 1: Si vous utilisez 'mouvement' (singulier)
CREATE TABLE IF NOT EXISTS mouvement (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produit_id INT NOT NULL,
    type ENUM('ENTREE', 'SORTIE') NOT NULL,
    quantite INT NOT NULL,
    date_mouvement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reference VARCHAR(100),
    utilisateur_id INT,
    FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE CASCADE,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE SET NULL,
    INDEX idx_produit (produit_id),
    INDEX idx_type (type),
    INDEX idx_date (date_mouvement)
) ENGINE=InnoDB;

-- Vérifier que la table commande a bien la colonne date_commande
-- Si elle n'existe pas, l'ajouter avec une valeur par défaut
ALTER TABLE commande 
ADD COLUMN IF NOT EXISTS date_commande DATE NOT NULL DEFAULT (CURRENT_DATE);

-- Vérifier que la table ligne_commande a bien la colonne prix (ou prix_unitaire)
-- Standardiser sur 'prix' pour correspondre au code Java
ALTER TABLE ligne_commande 
CHANGE COLUMN IF EXISTS prix_unitaire prix DECIMAL(10, 2) NOT NULL;

-- Afficher un résumé
SELECT 'Vérification terminée!' AS Message;
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'gestion_stocks' 
  AND TABLE_NAME IN ('commande', 'ligne_commande', 'mouvement', 'mouvements')
ORDER BY TABLE_NAME, ORDINAL_POSITION;
