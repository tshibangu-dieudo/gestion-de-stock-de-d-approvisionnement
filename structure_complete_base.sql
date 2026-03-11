-- STRUCTURE COMPLETE DE LA BASE DE DONNEES REELLE
-- Basée sur la structure découverte

USE gestion_stocks;

-- =============================================
-- TABLE COMMANDE (Structure réelle découverte)
-- =============================================
CREATE TABLE IF NOT EXISTS commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fournisseur_id INT NOT NULL,
    date DATE NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id)
);

-- =============================================
-- TABLE MOUVEMENT (à vérifier)
-- =============================================
-- Exécutez cette commande pour voir la structure :
-- DESCRIBE mouvement;

-- Structure probable basée sur le code existant :
CREATE TABLE IF NOT EXISTS mouvement (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produit_id INT NOT NULL,
    type ENUM('ENTREE', 'SORTIE') NOT NULL,
    quantite INT NOT NULL,
    date_mouvement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reference VARCHAR(100),
    FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE CASCADE
);

-- =============================================
-- AUTRES TABLES PRINCIPALES
-- =============================================

-- Table fournisseur
CREATE TABLE IF NOT EXISTS fournisseur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    telephone VARCHAR(20),
    email VARCHAR(100),
    adresse TEXT
);

-- Table produits
CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    description TEXT,
    prix DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    quantite_stock INT NOT NULL DEFAULT 0,
    seuil_alerte INT NOT NULL DEFAULT 10,
    categorie_id INT,
    code_barre VARCHAR(50) UNIQUE
);

-- Table categorie
CREATE TABLE IF NOT EXISTS categorie (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- Table utilisateurs
CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    salt VARCHAR(255),
    nom_complet VARCHAR(100),
    role ENUM('admin', 'magasinier') NOT NULL DEFAULT 'magasinier',
    actif BOOLEAN DEFAULT TRUE
);

-- =============================================
-- DONNEES DE TEST
-- =============================================

-- Fournisseurs
INSERT IGNORE INTO fournisseur (id, nom, telephone, email, adresse) VALUES
(1, 'TechSupply SA', '0123456789', 'contact@techsupply.com', '123 Rue de la Tech, Paris'),
(2, 'InfoDistrib', '0987654321', 'info@infodistrib.com', '456 Avenue du Commerce, Lyon'),
(3, 'BureauPro', '0147258369', 'ventes@bureaupro.com', '789 Boulevard des Affaires, Marseille');

-- Catégories
INSERT IGNORE INTO categorie (id, nom, description) VALUES
(1, 'Électronique', 'Produits électroniques et accessoires'),
(2, 'Informatique', 'Matériel informatique et périphériques'),
(3, 'Mobilier', 'Meubles et équipements de bureau'),
(4, 'Fournitures', 'Fournitures de bureau et consommables');

-- Produits
INSERT IGNORE INTO produits (id, nom, description, prix, quantite_stock, seuil_alerte, categorie_id, code_barre) VALUES
(1, 'Ordinateur Portable Dell', 'Dell Latitude 5520, i5, 8GB RAM', 899.99, 15, 5, 2, '1234567890123'),
(2, 'Souris Logitech', 'Souris sans fil Logitech M185', 19.99, 50, 10, 2, '2345678901234'),
(3, 'Clavier Mécanique', 'Clavier mécanique RGB', 79.99, 8, 5, 2, '3456789012345'),
(4, 'Écran 24 pouces', 'Moniteur Full HD 24 pouces', 149.99, 12, 3, 1, '4567890123456'),
(5, 'Chaise de Bureau', 'Chaise ergonomique avec accoudoirs', 199.99, 20, 5, 3, '5678901234567');

-- Utilisateurs
INSERT IGNORE INTO utilisateurs (id, username, password, nom_complet, role, actif) VALUES
(1, 'admin', 'admin123', 'Administrateur Système', 'admin', TRUE),
(2, 'magasinier', 'mag123', 'Jean Dupont', 'magasinier', TRUE);

-- Mouvements de test
INSERT IGNORE INTO mouvement (produit_id, type, quantite, date_mouvement, reference) VALUES
(1, 'ENTREE', 20, '2024-01-15 10:00:00', 'CMD-2024-001'),
(2, 'ENTREE', 100, '2024-01-15 10:30:00', 'CMD-2024-001'),
(1, 'SORTIE', 5, '2024-01-20 14:00:00', 'VENTE-001'),
(2, 'SORTIE', 50, '2024-01-22 09:00:00', 'VENTE-002'),
(3, 'ENTREE', 10, '2024-01-25 11:00:00', 'CMD-2024-002');

-- Commandes de test
INSERT IGNORE INTO commande (id, fournisseur_id, date, description) VALUES
(1, 1, '2024-02-01', 'Commande matériel informatique'),
(2, 2, '2024-02-05', 'Commande périphériques'),
(3, 3, '2024-02-10', 'Commande mobilier bureau');

-- =============================================
-- VERIFICATION
-- =============================================
SELECT 'VERIFICATION COMPLETE' as 'STATUS';
SELECT COUNT(*) as 'Fournisseurs' FROM fournisseur;
SELECT COUNT(*) as 'Produits' FROM produits;
SELECT COUNT(*) as 'Utilisateurs' FROM utilisateurs;
SELECT COUNT(*) as 'Mouvements' FROM mouvement;
SELECT COUNT(*) as 'Commandes' FROM commande;