package com.restaurant;

import com.restaurant.database.DatabaseConnection;
import org.junit.jupiter.api.Assumptions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Aides pour les tests d'intégration : ils sont IGNORÉS (pas en échec) si MySQL est inaccessible. */
public final class TestDb {

    private TestDb() {}

    public static boolean available() {
        try (Connection c = DatabaseConnection.getConnection()) {
            return c.isValid(2);
        } catch (Throwable e) {
            return false;
        }
    }

    /** À appeler au début de chaque test qui a besoin de la base. */
    public static void requireDb() {
        Assumptions.assumeTrue(available(), "MySQL (base smart_restaurant) non disponible : test ignoré");
    }

    public static void exec(String sql, Object... params) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }

    public static String unique(String prefix) {
        return prefix + "_" + System.nanoTime();
    }
}
