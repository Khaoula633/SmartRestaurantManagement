package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Recipe;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {

    private static final String SELECT =
            "SELECT r.plat_id, r.ingredient_id, r.quantite, i.nom, i.unite "
          + "FROM recettes r JOIN ingredients i ON i.id = r.ingredient_id "
          + "WHERE r.plat_id = ? ORDER BY i.nom";

    public List<Recipe> findByDish(int dishId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return findByDish(c, dishId);
        }
    }

    public List<Recipe> findByDish(Connection c, int dishId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT)) {
            ps.setInt(1, dishId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Recipe> list = new ArrayList<>();
                while (rs.next()) {
                    Recipe r = new Recipe(rs.getInt("plat_id"), rs.getInt("ingredient_id"), rs.getBigDecimal("quantite"));
                    r.setIngredientName(rs.getString("nom"));
                    r.setUnit(rs.getString("unite"));
                    list.add(r);
                }
                return list;
            }
        }
    }

    /** Ajoute la ligne, ou met à jour la quantité si l'ingrédient est déjà dans la recette. */
    public void upsert(Recipe r) throws SQLException {
        String sql = "INSERT INTO recettes (plat_id, ingredient_id, quantite) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE quantite = VALUES(quantite)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getDishId());
            ps.setInt(2, r.getIngredientId());
            ps.setBigDecimal(3, r.getQuantity());
            ps.executeUpdate();
        }
    }

    public void delete(int dishId, int ingredientId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM recettes WHERE plat_id = ? AND ingredient_id = ?")) {
            ps.setInt(1, dishId);
            ps.setInt(2, ingredientId);
            ps.executeUpdate();
        }
    }
}
