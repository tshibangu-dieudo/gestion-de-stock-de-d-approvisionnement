package com.example.examens.dao;

import com.example.examens.model.Mouvement;
import com.example.examens.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MouvementDAO {

    public List<Mouvement> findAll() throws SQLException {
        List<Mouvement> mouvements = new ArrayList<>();
        String sql = "SELECT m.*, p.nom AS produit_nom " +
                    "FROM mouvement m " +
                    "LEFT JOIN produits p ON m.produit_id = p.id " +
                    "ORDER BY m.date_mouvement DESC";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                mouvements.add(mapResultSetToMouvement(rs));
            }
        }
        return mouvements;
    }

    public List<Mouvement> findByProduitId(int produitId) throws SQLException {
        List<Mouvement> mouvements = new ArrayList<>();
        String sql = "SELECT m.*, p.nom AS produit_nom " +
                    "FROM mouvement m " +
                    "LEFT JOIN produits p ON m.produit_id = p.id " +
                    "WHERE m.produit_id = ? " +
                    "ORDER BY m.date_mouvement DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, produitId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                mouvements.add(mapResultSetToMouvement(rs));
            }
        }
        return mouvements;
    }

    public List<Mouvement> findByType(String type) throws SQLException {
        List<Mouvement> mouvements = new ArrayList<>();
        String sql = "SELECT m.*, p.nom AS produit_nom " +
                    "FROM mouvement m " +
                    "LEFT JOIN produits p ON m.produit_id = p.id " +
                    "WHERE m.type = ? " +
                    "ORDER BY m.date_mouvement DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                mouvements.add(mapResultSetToMouvement(rs));
            }
        }
        return mouvements;
    }

    public void insert(Mouvement mouvement) throws SQLException {
        String sql = "INSERT INTO mouvement (produit_id, type, quantite, date_mouvement, reference) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, mouvement.getProduitId());
            stmt.setString(2, mouvement.getType());
            stmt.setInt(3, mouvement.getQuantite());
            stmt.setObject(4, mouvement.getDateMouvement());
            stmt.setString(5, mouvement.getReference());
            
            stmt.executeUpdate();
        }
    }

    private Mouvement mapResultSetToMouvement(ResultSet rs) throws SQLException {
        return new Mouvement(
            rs.getInt("id"),
            rs.getInt("produit_id"),
            rs.getString("produit_nom"),
            rs.getString("type"),
            rs.getInt("quantite"),
            rs.getTimestamp("date_mouvement").toLocalDateTime(),
            rs.getString("reference")
        );
    }
}
