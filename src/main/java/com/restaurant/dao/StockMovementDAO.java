package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.StockMovement;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StockMovementDAO {

    private static final String BASE =
            "SELECT m.id, m.ingredient_id, m.fournisseur_id, m.utilisateur_id, m.type, m.quantite, "
          + "m.date_mouvement, m.commentaire, i.nom AS ingredient, i.unite, f.nom AS fournisseur "
          + "FROM mouvements_stock m "
          + "JOIN ingredients i ON i.id = m.ingredient_id "
          + "LEFT JOIN fournisseurs f ON f.id = m.fournisseur_id";

    private static StockMovement map(ResultSet rs) throws SQLException {
        StockMovement m = new StockMovement();
        m.setId(rs.getInt("id"));
        m.setIngredientId(rs.getInt("ingredient_id"));
        int sup = rs.getInt("fournisseur_id");
        m.setSupplierId(rs.wasNull() ? null : sup);
        int usr = rs.getInt("utilisateur_id");
        m.setUserId(rs.wasNull() ? null : usr);
        m.setType(StockMovement.Type.valueOf(rs.getString("type")));
        m.setQuantity(rs.getBigDecimal("quantite"));
        m.setDate(rs.getTimestamp("date_mouvement").toLocalDateTime());
        m.setComment(rs.getString("commentaire"));
        m.setIngredientName(rs.getString("ingredient"));
        m.setUnit(rs.getString("unite"));
        m.setSupplierName(rs.getString("fournisseur"));
        return m;
    }

    /** Insère un mouvement dans la transaction de l'appelant. */
    public int insert(Connection c, StockMovement m) throws SQLException {
        String sql = "INSERT INTO mouvements_stock (ingredient_id, fournisseur_id, utilisateur_id, type, quantite, commentaire) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getIngredientId());
            if (m.getSupplierId() == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, m.getSupplierId());
            if (m.getUserId() == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, m.getUserId());
            ps.setString(4, m.getType().name());
            ps.setBigDecimal(5, m.getQuantity());
            ps.setString(6, m.getComment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) m.setId(keys.getInt(1));
            }
            return m.getId();
        }
    }

    /** Historique filtrable (tous les filtres sont optionnels). Limité aux 1000 derniers mouvements. */
    public List<StockMovement> find(Integer ingredientId, StockMovement.Type type,
                                    LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (ingredientId != null) { sql.append(" AND m.ingredient_id = ?"); params.add(ingredientId); }
        if (type != null)         { sql.append(" AND m.type = ?");          params.add(type.name()); }
        if (from != null)         { sql.append(" AND m.date_mouvement >= ?"); params.add(Timestamp.valueOf(from.atStartOfDay())); }
        if (to != null)           { sql.append(" AND m.date_mouvement < ?");  params.add(Timestamp.valueOf(to.plusDays(1).atStartOfDay())); }
        sql.append(" ORDER BY m.date_mouvement DESC, m.id DESC LIMIT 1000");

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<StockMovement> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }
}
