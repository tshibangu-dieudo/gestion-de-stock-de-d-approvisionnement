package com.example.examens.service;

import com.example.examens.dao.MouvementDAO;
import com.example.examens.dao.ProduitDAO;
import com.example.examens.model.Mouvement;
import com.example.examens.model.Produit;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier pour la gestion du stock
 */
public class StockService {

    private final ProduitDAO produitDAO;
    private final MouvementDAO mouvementDAO;

    public StockService() {
        this.produitDAO = new ProduitDAO();
        this.mouvementDAO = new MouvementDAO();
    }

    /**
     * Récupère tous les produits
     */
    public List<Produit> getAllProduits() throws SQLException {
        return produitDAO.findAll();
    }

    /**
     * Récupère les produits en alerte (stock <= seuil)
     */
    public List<Produit> getProduitsEnAlerte() throws SQLException {
        return produitDAO.findProduitsEnAlerte();
    }

    /**
     * Recherche des produits par nom
     */
    public List<Produit> rechercherProduits(String nom) throws SQLException {
        return produitDAO.findByNom(nom);
    }

    /**
     * Récupère tous les mouvements
     */
    public List<Mouvement> getAllMouvements() throws SQLException {
        return mouvementDAO.findAll();
    }

    /**
     * Récupère les mouvements d'un produit
     */
    public List<Mouvement> getMouvementsByProduit(int produitId) throws SQLException {
        return mouvementDAO.findByProduitId(produitId);
    }

    /**
     * Ajoute un mouvement de stock (entrée ou sortie)
     * Met à jour automatiquement le stock du produit
     */
    public void ajouterMouvement(int produitId, String type, int quantite, String reference) 
            throws SQLException, StockException {
        
        // Récupérer le produit
        Produit produit = produitDAO.findById(produitId);
        if (produit == null) {
            throw new StockException("Produit introuvable");
        }

        // Vérifier le stock pour les sorties
        if ("SORTIE".equals(type)) {
            if (quantite > produit.getQuantite()) {
                throw new StockException(
                    String.format("Stock insuffisant. Disponible: %d, Demandé: %d", 
                    produit.getQuantite(), quantite)
                );
            }
        }

        // Calculer la nouvelle quantité
        int nouvelleQuantite = "ENTREE".equals(type) ? 
            produit.getQuantite() + quantite : 
            produit.getQuantite() - quantite;

        // Créer le mouvement
        Mouvement mouvement = new Mouvement(
            0, // ID auto-généré
            produitId,
            produit.getNom(),
            type,
            quantite,
            LocalDateTime.now(),
            reference
        );

        // Insérer le mouvement
        mouvementDAO.insert(mouvement);

        // Mettre à jour le stock
        produitDAO.updateStock(produitId, nouvelleQuantite);
    }

    /**
     * Vérifie si un produit est en alerte
     */
    public boolean isProduitEnAlerte(Produit produit) {
        return produit.getQuantite() <= produit.getSeuilAlerte();
    }

    /**
     * Compte le nombre de produits en alerte
     */
    public int countProduitsEnAlerte() throws SQLException {
        return getProduitsEnAlerte().size();
    }

    /**
     * Exception personnalisée pour les erreurs de stock
     */
    public static class StockException extends Exception {
        public StockException(String message) {
            super(message);
        }
    }
}
