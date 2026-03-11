-- Script de création de la base de données pour le système de gestion de stock
-- Auteur: Système de gestion EXAMENS
-- Date: 2024

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS gestion_stocks CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_stocks;

-- Table des catégories
CREATE TABLE IF NOT EXISTS categorie (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nom (nom)
) ENGINE=InnoDB;

-- Table des fournisseurs
CREATE TABLE IF NOT EXISTS fournisseur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    telephone VARCHAR(20),
    email VARCHAR(100),
    adresse TEXT,
    actif BOOLEAN DEFAULT TRUE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nom (nom)
) ENGINE=InnoDB;

-- Table des produits
CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    description TEXT,
    prix DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    quantite_stock INT NOT NULL DEFAULT 0,
    seuil_alerte INT NOT NULL DEFAULT 10,
    categorie_id INT,
    code_barre VARCHAR(50) UNIQUE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (categorie_id) REFERENCES categorie(id) ON DELETE SET NULL,
    INDEX idx_nom (nom),
    INDEX idx_code_barre (code_barre),
    INDEX idx_categorie (categorie_id)
) ENGINE=InnoDB;

-- Table des utilisateurs
CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    salt VARCHAR(255),
    nom_complet VARCHAR(100),
    email VARCHAR(100),
    role ENUM('admin', 'magasinier') NOT NULL DEFAULT 'magasinier',
    actif BOOLEAN DEFAULT TRUE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    derniere_connexion TIMESTAMP NULL,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB;

-- Table des mouvements de stock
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

-- Table des commandes
CREATE TABLE IF NOT EXISTS commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id INT NOT NULL,
    date_commande DATE NOT NULL,
    statut ENUM('EN_ATTENTE', 'VALIDEE', 'RECUE', 'ANNULEE') DEFAULT 'EN_ATTENTE',
    description TEXT,
    montant_total DECIMAL(10, 2) DEFAULT 0.00,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id) ON DELETE CASCADE,
    INDEX idx_fournisseur (fournisseur_id),
    INDEX idx_date (date_commande),
    INDEX idx_statut (statut)
) ENGINE=InnoDB;

-- Table des lignes de commande
CREATE TABLE IF NOT EXISTS ligne_commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commande_id INT NOT NULL,
    produit_id INT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (commande_id) REFERENCES commande(id) ON DELETE CASCADE,
    FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE CASCADE,
    INDEX idx_commande (commande_id),
    INDEX idx_produit (produit_id)
) ENGINE=InnoDB;

-- Insertion des données de test

-- Catégories
INSERT INTO categorie (nom, description) VALUES
('Électronique', 'Produits électroniques et accessoires'),
('Informatique', 'Matériel informatique et périphériques'),
('Mobilier', 'Meubles et équipements de bureau'),
('Fournitures', 'Fournitures de bureau et consommables');

-- Fournisseurs
INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES
('TechSupply SA', '0123456789', 'contact@techsupply.com', '123 Rue de la Tech, Paris'),
('InfoDistrib', '0987654321', 'info@infodistrib.com', '456 Avenue du Commerce, Lyon'),
('BureauPro', '0147258369', 'ventes@bureaupro.com', '789 Boulevard des Affaires, Marseille');

-- Utilisateurs (mot de passe en clair pour test - À SÉCURISER EN PRODUCTION)
INSERT INTO utilisateurs (username, password, nom_complet, email, role, actif) VALUES
('admin', 'admin123', 'Administrateur Système', 'admin@gestionstock.com', 'admin', TRUE),
('magasinier', 'mag123', 'Jean Dupont', 'magasinier@gestionstock.com', 'magasinier', TRUE),
('magasinier2', 'mag456', 'Marie Martin', 'marie@gestionstock.com', 'magasinier', TRUE);

-- Produits
INSERT INTO produits (nom, description, prix, quantite_stock, seuil_alerte, categorie_id, code_barre) VALUES
('Ordinateur Portable Dell', 'Dell Latitude 5520, i5, 8GB RAM', 899.99, 15, 5, 2, '1234567890123'),
('Souris Logitech', 'Souris sans fil Logitech M185', 19.99, 50, 10, 2, '2345678901234'),
('Clavier Mécanique', 'Clavier mécanique RGB', 79.99, 8, 5, 2, '3456789012345'),
('Écran 24 pouces', 'Moniteur Full HD 24 pouces', 149.99, 12, 3, 1, '4567890123456'),
('Chaise de Bureau', 'Chaise ergonomique avec accoudoirs', 199.99, 20, 5, 3, '5678901234567'),
('Bureau Réglable', 'Bureau réglable en hauteur', 399.99, 3, 2, 3, '6789012345678'),
('Ramette Papier A4', 'Papier blanc 80g, 500 feuilles', 4.99, 100, 20, 4, '7890123456789'),
('Stylos Bic', 'Lot de 10 stylos bleus', 2.99, 200, 50, 4, '8901234567890');

-- Mouvements de stock (historique)
INSERT INTO mouvements (produit_id, type, quantite, date_mouvement, reference, utilisateur_id) VALUES
(1, 'ENTREE', 20, '2024-01-15 10:00:00', 'CMD-2024-001', 2),
(2, 'ENTREE', 100, '2024-01-15 10:30:00', 'CMD-2024-001', 2),
(1, 'SORTIE', 5, '2024-01-20 14:00:00', 'VENTE-001', 2),
(2, 'SORTIE', 50, '2024-01-22 09:00:00', 'VENTE-002', 2),
(3, 'ENTREE', 10, '2024-01-25 11:00:00', 'CMD-2024-002', 2),
(4, 'ENTREE', 15, '2024-02-01 08:00:00', 'CMD-2024-003', 2),
(5, 'ENTREE', 25, '2024-02-05 10:00:00', 'CMD-2024-004', 2),
(7, 'ENTREE', 150, '2024-02-10 09:00:00', 'CMD-2024-005', 2),
(8, 'ENTREE', 300, '2024-02-10 09:30:00', 'CMD-2024-005', 2),
(3, 'SORTIE', 2, '2024-02-15 14:00:00', 'VENTE-003', 2);

-- Commandes
INSERT INTO commande (fournisseur_id, date_commande, statut, description, montant_total) VALUES
(1, '2024-01-10', 'RECUE', 'Commande matériel informatique', 2199.80),
(2, '2024-01-20', 'RECUE', 'Commande claviers', 799.90),
(3, '2024-02-01', 'VALIDEE', 'Commande mobilier bureau', 5999.75);

-- Lignes de commande
INSERT INTO ligne_commande (commande_id, produit_id, quantite, prix_unitaire) VALUES
(1, 1, 20, 899.99),
(1, 2, 100, 19.99),
(2, 3, 10, 79.99),
(3, 4, 15, 149.99),
(3, 5, 25, 199.99);

-- Vue pour les produits avec alertes de stock
CREATE OR REPLACE VIEW v_produits_alerte AS
SELECT 
    p.id,
    p.nom,
    p.quantite_stock,
    p.seuil_alerte,
    c.nom AS categorie,
    CASE 
        WHEN p.quantite_stock = 0 THEN 'RUPTURE'
        WHEN p.quantite_stock <= p.seuil_alerte THEN 'ALERTE'
        ELSE 'OK'
    END AS statut_stock
FROM produits p
LEFT JOIN categorie c ON p.categorie_id = c.id
WHERE p.quantite_stock <= p.seuil_alerte
ORDER BY p.quantite_stock ASC;

-- Vue pour les statistiques des mouvements
CREATE OR REPLACE VIEW v_stats_mouvements AS
SELECT 
    p.nom AS produit,
    COUNT(m.id) AS nb_mouvements,
    SUM(CASE WHEN m.type = 'ENTREE' THEN m.quantite ELSE 0 END) AS total_entrees,
    SUM(CASE WHEN m.type = 'SORTIE' THEN m.quantite ELSE 0 END) AS total_sorties,
    MAX(m.date_mouvement) AS dernier_mouvement
FROM produits p
LEFT JOIN mouvements m ON p.id = m.produit_id
GROUP BY p.id, p.nom
ORDER BY nb_mouvements DESC;

-- Procédure stockée pour ajouter un mouvement avec mise à jour automatique du stock
DELIMITER //

CREATE PROCEDURE sp_ajouter_mouvement(
    IN p_produit_id INT,
    IN p_type VARCHAR(10),
    IN p_quantite INT,
    IN p_reference VARCHAR(100),
    IN p_utilisateur_id INT
)
BEGIN
    DECLARE v_quantite_actuelle INT;
    DECLARE v_nouvelle_quantite INT;
    
    -- Récupérer la quantité actuelle
    SELECT quantite_stock INTO v_quantite_actuelle 
    FROM produits 
    WHERE id = p_produit_id;
    
    -- Calculer la nouvelle quantité
    IF p_type = 'ENTREE' THEN
        SET v_nouvelle_quantite = v_quantite_actuelle + p_quantite;
    ELSE
        SET v_nouvelle_quantite = v_quantite_actuelle - p_quantite;
        
        -- Vérifier si le stock est suffisant
        IF v_nouvelle_quantite < 0 THEN
            SIGNAL SQLSTATE '45000' 
            SET MESSAGE_TEXT = 'Stock insuffisant pour cette sortie';
        END IF;
    END IF;
    
    -- Insérer le mouvement
    INSERT INTO mouvements (produit_id, type, quantite, reference, utilisateur_id)
    VALUES (p_produit_id, p_type, p_quantite, p_reference, p_utilisateur_id);
    
    -- Mettre à jour le stock
    UPDATE produits 
    SET quantite_stock = v_nouvelle_quantite 
    WHERE id = p_produit_id;
    
END //

DELIMITER ;

-- Afficher un résumé
SELECT 'Base de données créée avec succès!' AS Message;
SELECT COUNT(*) AS 'Nombre de catégories' FROM categorie;
SELECT COUNT(*) AS 'Nombre de fournisseurs' FROM fournisseur;
SELECT COUNT(*) AS 'Nombre de produits' FROM produits;
SELECT COUNT(*) AS 'Nombre d\'utilisateurs' FROM utilisateurs;
SELECT COUNT(*) AS 'Nombre de mouvements' FROM mouvements;
