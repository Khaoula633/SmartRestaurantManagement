package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Order;
import com.restaurant.model.enums.OrderStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table commandes. [ABDELHADI] */
public class OrderDAO {

    private final OrderItemDAO itemDAO = new OrderItemDAO();

    public List<Order> findAll() throws SQLException {
        String sql = """
            SELECT c.id, c.table_id, t.numero AS table_numero,
                   c.serveur_id, CONCAT(u.prenom, ' ', u.nom) AS serveur_nom,
                   c.statut, c.total, c.date_creation
            FROM commandes c
            JOIN tables_restaurant t ON t.id = c.table_id
            JOIN utilisateurs u ON u.id = c.serveur_id
            ORDER BY c.date_creation DESC
            """;
        List<Order> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = mapOrder(rs);
                o.setItems(itemDAO.findByOrderId(o.getId()));
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> findByStatus(OrderStatus status) throws SQLException {
        String sql = """
            SELECT c.id, c.table_id, t.numero AS table_numero,
                   c.serveur_id, CONCAT(u.prenom, ' ', u.nom) AS serveur_nom,
                   c.statut, c.total, c.date_creation
            FROM commandes c
            JOIN tables_restaurant t ON t.id = c.table_id
            JOIN utilisateurs u ON u.id = c.serveur_id
            WHERE c.statut = ?
            ORDER BY c.date_creation ASC
            """;
        List<Order> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrder(rs);
                    o.setItems(itemDAO.findByOrderId(o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public int insert(Order order) throws SQLException {
        String sql = "INSERT INTO commandes (table_id, serveur_id, statut, total) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getTableId());
            ps.setInt(2, order.getServeurId());
            ps.setString(3, order.getStatut().name());
            ps.setDouble(4, order.getTotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    order.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Échec de la création de la commande (aucun ID généré).");
    }

    public void updateStatus(int orderId, OrderStatus status) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE commandes SET statut = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public void updateTotal(int orderId, double total) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE commandes SET total = ? WHERE id = ?")) {
            ps.setDouble(1, total);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public void delete(int orderId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM commandes WHERE id = ?")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setTableId(rs.getInt("table_id"));
        o.setTableNumero(rs.getInt("table_numero"));
        o.setServeurId(rs.getInt("serveur_id"));
        o.setServeurNom(rs.getString("serveur_nom"));
        o.setStatut(OrderStatus.valueOf(rs.getString("statut")));
        o.setTotal(rs.getDouble("total"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) o.setDateCreation(ts.toLocalDateTime());
        return o;
    }
    /** Commandes non encore facturées (et non annulées). */
    public List<Order> findUnpaid() throws SQLException {
        String sql = """
            SELECT c.id, c.table_id, t.numero AS table_numero,
                   c.serveur_id, CONCAT(u.prenom, ' ', u.nom) AS serveur_nom,
                   c.statut, c.total, c.date_creation
            FROM commandes c
            JOIN tables_restaurant t ON t.id = c.table_id
            JOIN utilisateurs u ON u.id = c.serveur_id
            LEFT JOIN factures f ON f.commande_id = c.id
            WHERE f.id IS NULL AND c.statut <> 'ANNULEE'
            ORDER BY c.date_creation ASC
            """;
        List<Order> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = mapOrder(rs);
                o.setItems(itemDAO.findByOrderId(o.getId()));
                list.add(o);
            }
        }
        return list;
    }
}