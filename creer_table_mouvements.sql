-- Script pour créer la table mouvements si elle n'existe pas
-- Base de données: gestion_stocks

USE gestion_stocks;

-- Vérifier et créer la table mouvements
CREATE TABLE IF NOT EXISTS mouvements (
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

-- Vérifier si la table existe maintenant
SELECT 'Table mouvements créée avec succès!' AS Message;

-- Afficher la structure de la table
DESCRIBE mouvements;

-- Compter les enregistrements existants
SELECT COUNT(*) AS 'Nombre de mouvements' FROM mouvements;
