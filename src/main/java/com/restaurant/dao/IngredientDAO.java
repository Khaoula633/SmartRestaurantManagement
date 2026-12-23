package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Ingredient;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientDAO {

    private static final String COLS = "id, nom, unite, quantite_stock, seuil_alerte";

    private static Ingredient map(ResultSet rs) throws SQLException {
        Ingredient i = new Ingredient();
        i.setId(rs.getInt("id"));
        i.setName(rs.getString("nom"));
        i.setUnit(rs.getString("unite"));
        i.setStockQuantity(rs.getBigDecimal("quantite_stock"));
        i.setAlertThreshold(rs.getBigDecimal("seuil_alerte"));
        return i;
    }

    public List<Ingredient> findAll() throws SQLException {
        return query("SELECT " + COLS + " FROM ingredients ORDER BY nom");
    }

    /** Ingrédients sous le seuil (vue SQL v_stock_faible). */
    public List<Ingredient> findLowStock() throws SQLException {
        return query("SELECT " + COLS + " FROM v_stock_faible ORDER BY nom");
    }

    private List<Ingredient> query(String sql) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Ingredient> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public Ingredient findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return findById(c, id);
        }
    }

    public Ingredient findById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM ingredients WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Lecture avec verrou (SELECT ... FOR UPDATE) : évite deux mises à jour concurrentes du même stock. */
    public Ingredient findByIdForUpdate(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM ingredients WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Ingredient i) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return insert(c, i);
        }
    }

    /** Le stock initial est toujours 0 : les quantités passent par les mouvements de stock. */
    public int insert(Connection c, Ingredient i) throws SQLException {
        String sql = "INSERT INTO ingredients (nom, unite, quantite_stock, seuil_alerte) VALUES (?, ?, 0, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.getName());
            ps.setString(2, i.getUnit());
            ps.setBigDecimal(3, i.getAlertThreshold());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) i.setId(keys.getInt(1));
            }
            return i.getId();
        }
    }

    /** Modifie nom, unité et seuil (jamais la quantité : voir StockService). */
    public void update(Ingredient i) throws SQLException {
        String sql = "UPDATE ingredients SET nom = ?, unite = ?, seuil_alerte = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getName());
            ps.setString(2, i.getUnit());
            ps.setBigDecimal(3, i.getAlertThreshold());
            ps.setInt(4, i.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM ingredients WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Ajoute delta (positif ou négatif) à la quantité en stock. */
    public void addToStock(Connection c, int ingredientId, BigDecimal delta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE ingredients SET quantite_stock = quantite_stock + ? WHERE id = ?")) {
            ps.setBigDecimal(1, delta);
            ps.setInt(2, ingredientId);
            ps.executeUpdate();
        }
    }
}
