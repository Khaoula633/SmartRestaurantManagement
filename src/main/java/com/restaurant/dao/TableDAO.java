package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.enums.TableStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table tables_restaurant. [KHAWLA] */
public class TableDAO {

    public List<RestaurantTable> findAll() throws SQLException {
        List<RestaurantTable> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id, numero, capacite, statut FROM tables_restaurant ORDER BY numero");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new RestaurantTable(rs.getInt("id"), rs.getInt("numero"),
                    rs.getInt("capacite"), TableStatus.valueOf(rs.getString("statut"))));
            }
        }
        return list;
    }

    public void updateStatus(int id, TableStatus status) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE tables_restaurant SET statut=? WHERE id=?")) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
