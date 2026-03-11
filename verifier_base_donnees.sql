-- Script de vérification complète de la base de données gestion_stocks
-- Exécutez ce script pour voir l'état actuel de votre base

USE gestion_stocks;

-- 1. Lister toutes les tables
SELECT '========== TABLES EXISTANTES ==========' AS '';
SHOW TABLES;

-- 2. Vérifier la table categorie
SELECT '' AS '';
SELECT '========== TABLE CATEGORIE ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✓ Table categorie existe avec ', COUNT(*), ' enregistrements')
        ELSE '✗ Table categorie est vide'
    END AS Statut
FROM categorie;

-- 3. Vérifier la table produits
SELECT '' AS '';
SELECT '========== TABLE PRODUITS ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✓ Table produits existe avec ', COUNT(*), ' enregistrements')
        ELSE '✗ Table produits est vide'
    END AS Statut
FROM produits;

-- 4. Vérifier la table fournisseur
SELECT '' AS '';
SELECT '========== TABLE FOURNISSEUR ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✓ Table fournisseur existe avec ', COUNT(*), ' enregistrements')
        ELSE '✗ Table fournisseur est vide'
    END AS Statut
FROM fournisseur;

-- 5. Vérifier la table utilisateurs
SELECT '' AS '';
SELECT '========== TABLE UTILISATEURS ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✓ Table utilisateurs existe avec ', COUNT(*), ' enregistrements')
        ELSE '✗ Table utilisateurs est vide'
    END AS Statut
FROM utilisateurs;

-- Afficher les utilisateurs
SELECT username, role, actif FROM utilisateurs;

-- 6. Vérifier la table mouvements (CRITIQUE)
SELECT '' AS '';
SELECT '========== TABLE MOUVEMENTS (CRITIQUE) ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) >= 0 THEN CONCAT('✓ Table mouvements existe avec ', COUNT(*), ' enregistrements')
    END AS Statut
FROM mouvements;

-- 7. Vérifier la table commande
SELECT '' AS '';
SELECT '========== TABLE COMMANDE ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✓ Table commande existe avec ', COUNT(*), ' enregistrements')
        ELSE '✗ Table commande est vide'
    END AS Statut
FROM commande;

-- 8. Vérifier la table ligne_commande
SELECT '' AS '';
SELECT '========== TABLE LIGNE_COMMANDE ==========' AS '';
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN CONCAT('✓ Table ligne_commande existe avec ', COUNT(*), ' enregistrements')
        ELSE '✗ Table ligne_commande est vide'
    END AS Statut
FROM ligne_commande;

-- 9. Résumé global
SELECT '' AS '';
SELECT '========== RÉSUMÉ GLOBAL ==========' AS '';
SELECT 
    (SELECT COUNT(*) FROM categorie) AS 'Catégories',
    (SELECT COUNT(*) FROM produits) AS 'Produits',
    (SELECT COUNT(*) FROM fournisseur) AS 'Fournisseurs',
    (SELECT COUNT(*) FROM utilisateurs) AS 'Utilisateurs',
    (SELECT COUNT(*) FROM mouvements) AS 'Mouvements',
    (SELECT COUNT(*) FROM commande) AS 'Commandes',
    (SELECT COUNT(*) FROM ligne_commande) AS 'Lignes Commande';

-- 10. Vérifier les produits avec leur stock
SELECT '' AS '';
SELECT '========== STOCK DES PRODUITS ==========' AS '';
SELECT 
    id,
    nom,
    quantite_stock AS stock,
    seuil_alerte AS seuil,
    CASE 
        WHEN quantite_stock = 0 THEN '🔴 RUPTURE'
        WHEN quantite_stock <= seuil_alerte THEN '🟠 ALERTE'
        ELSE '🟢 OK'
    END AS statut
FROM produits
ORDER BY quantite_stock ASC
LIMIT 10;

SELECT '' AS '';
SELECT '========== FIN DE LA VÉRIFICATION ==========' AS '';
