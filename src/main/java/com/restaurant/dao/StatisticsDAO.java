package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Requêtes statistiques (utilise les vues SQL v_chiffre_affaires_jour et v_classement_plats). [KHAWLA] */
public class StatisticsDAO {

    private double scalarDouble(String sql) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public double revenueToday() throws SQLException {
        return scalarDouble("SELECT COALESCE(SUM(chiffre_affaires),0) FROM v_chiffre_affaires_jour WHERE jour = CURDATE()");
    }

    public int ordersToday() throws SQLException {
        return (int) scalarDouble("SELECT COUNT(*) FROM commandes WHERE DATE(date_creation) = CURDATE() AND statut <> 'ANNULEE'");
    }

    public int reservationsToday() throws SQLException {
        return (int) scalarDouble("SELECT COUNT(*) FROM reservations WHERE DATE(date_reservation) = CURDATE() AND statut = 'CONFIRMEE'");
    }

    public int freeTables() throws SQLException {
        return (int) scalarDouble("SELECT COUNT(*) FROM tables_restaurant WHERE statut = 'LIBRE'");
    }

    public int totalTables() throws SQLException {
        return (int) scalarDouble("SELECT COUNT(*) FROM tables_restaurant");
    }

    /** Chiffre d'affaires par mois (clé 1..12) pour une année. */
    public Map<Integer, Double> revenueByMonth(int year) throws SQLException {
        Map<Integer, Double> map = new LinkedHashMap<>();
        String sql = "SELECT MONTH(jour) AS m, SUM(chiffre_affaires) AS ca FROM v_chiffre_affaires_jour "
                   + "WHERE YEAR(jour) = ? GROUP BY MONTH(jour) ORDER BY m";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getInt("m"), rs.getDouble("ca"));
            }
        }
        return map;
    }

    /** Nombre de commandes (hors annulées) par mois (clé 1..12) pour une année. */
    public Map<Integer, Integer> ordersByMonth(int year) throws SQLException {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT MONTH(date_creation) AS m, COUNT(*) AS n FROM commandes "
                   + "WHERE YEAR(date_creation) = ? AND statut <> 'ANNULEE' GROUP BY MONTH(date_creation) ORDER BY m";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getInt("m"), rs.getInt("n"));
            }
        }
        return map;
    }

    /** Plats les plus vendus : nom -> quantité vendue. */
    public Map<String, Integer> topDishes(int limit) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT nom, quantite_vendue FROM v_classement_plats LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString("nom"), rs.getInt("quantite_vendue"));
            }
        }
        return map;
    }
}
