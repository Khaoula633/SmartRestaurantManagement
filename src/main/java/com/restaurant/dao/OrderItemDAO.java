package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table lignes_commande. [ABDELHADI] */
public class OrderItemDAO {

    public List<OrderItem> findByOrderId(int orderId) throws SQLException {
        String sql = """
            SELECT lc.id, lc.commande_id, lc.plat_id, p.nom AS plat_nom,
                   lc.quantite, lc.prix_unitaire, lc.remarque
            FROM lignes_commande lc
            JOIN plats p ON p.id = lc.plat_id
            WHERE lc.commande_id = ?
            """;
        List<OrderItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setCommandeId(rs.getInt("commande_id"));
                    item.setPlatId(rs.getInt("plat_id"));
                    item.setPlatNom(rs.getString("plat_nom"));
                    item.setQuantite(rs.getInt("quantite"));
                    item.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                    item.setRemarque(rs.getString("remarque"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    public void insert(OrderItem item) throws SQLException {
        String sql = "INSERT INTO lignes_commande (commande_id, plat_id, quantite, prix_unitaire, remarque) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getCommandeId());
            ps.setInt(2, item.getPlatId());
            ps.setInt(3, item.getQuantite());
            ps.setDouble(4, item.getPrixUnitaire());
            ps.setString(5, item.getRemarque());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) item.setId(keys.getInt(1));
            }
        }
    }

    public void deleteByOrderId(int orderId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM lignes_commande WHERE commande_id = ?")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }
}