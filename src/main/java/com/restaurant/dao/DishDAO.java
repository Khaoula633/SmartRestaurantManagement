package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Dish;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DishDAO {

    private static final String BASE =
            "SELECT p.id, p.categorie_id, p.nom, p.description, p.prix, p.disponible, p.image_path, c.nom AS categorie "
                    + "FROM plats p JOIN categories c ON c.id = p.categorie_id";

    private static Dish map(ResultSet rs) throws SQLException {
        Dish d = new Dish();
        d.setId(rs.getInt("id"));
        d.setCategoryId(rs.getInt("categorie_id"));
        d.setName(rs.getString("nom"));
        d.setDescription(rs.getString("description"));
        d.setPrice(rs.getBigDecimal("prix"));
        d.setAvailable(rs.getBoolean("disponible"));
        d.setImagePath(rs.getString("image_path"));
        d.setCategoryName(rs.getString("categorie"));
        return d;
    }

    public List<Dish> findAll() throws SQLException {
        return search(null, null, null);
    }

    /**
     * Recherche / filtrage (F-25).
     * @param text        texte cherché dans le nom ou la description (null = pas de filtre)
     * @param categoryId  catégorie (null = toutes)
     * @param available   true = disponibles, false = indisponibles, null = tous
     */
    public List<Dish> search(String text, Integer categoryId, Boolean available) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (text != null && !text.isBlank()) {
            sql.append(" AND (p.nom LIKE ? OR p.description LIKE ?)");
            String like = "%" + text.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (categoryId != null) {
            sql.append(" AND p.categorie_id = ?");
            params.add(categoryId);
        }
        if (available != null) {
            sql.append(" AND p.disponible = ?");
            params.add(available);
        }
        sql.append(" ORDER BY c.nom, p.nom");

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Dish> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public Dish findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(BASE + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Dish d) throws SQLException {
        String sql = "INSERT INTO plats (categorie_id, nom, description, prix, disponible, image_path) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getCategoryId());
            ps.setString(2, d.getName());
            ps.setString(3, d.getDescription());
            ps.setBigDecimal(4, d.getPrice());
            ps.setBoolean(5, d.isAvailable());
            ps.setString(6, d.getImagePath());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) d.setId(keys.getInt(1));
            }
            return d.getId();
        }
    }

    public void update(Dish d) throws SQLException {
        String sql = "UPDATE plats SET categorie_id = ?, nom = ?, description = ?, prix = ?, disponible = ?, image_path = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getCategoryId());
            ps.setString(2, d.getName());
            ps.setString(3, d.getDescription());
            ps.setBigDecimal(4, d.getPrice());
            ps.setBoolean(5, d.isAvailable());
            ps.setString(6, d.getImagePath());
            ps.setInt(7, d.getId());
            ps.executeUpdate();
        }
    }

    public void setAvailable(int dishId, boolean available) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE plats SET disponible = ? WHERE id = ?")) {
            ps.setBoolean(1, available);
            ps.setInt(2, dishId);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM plats WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * RG-03 : marque indisponible tout plat dont au moins un ingrédient n'est plus
     * en quantité suffisante pour UNE portion. Retourne le nombre de plats désactivés.
     * Utilise la connexion fournie (appelé dans la transaction de StockService).
     */
    public int disableUnpreparableDishes(Connection c) throws SQLException {
        String sql = "UPDATE plats p SET p.disponible = FALSE WHERE p.disponible = TRUE AND EXISTS ("
                + "SELECT 1 FROM recettes r JOIN ingredients i ON i.id = r.ingredient_id "
                + "WHERE r.plat_id = p.id AND i.quantite_stock < r.quantite)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }
}