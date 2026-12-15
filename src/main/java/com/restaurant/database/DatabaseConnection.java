package com.restaurant.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Connexion MySQL. Lit src/main/resources/db.properties
 * (copier db.properties.example en db.properties et mettre vos identifiants).
 * Utilisation dans les DAO :
 *   try (Connection c = DatabaseConnection.getConnection()) { ... }
 * [KHAWLA]
 */
public final class DatabaseConnection {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                    "db.properties introuvable. Copiez db.properties.example en db.properties "
                    + "dans src/main/resources et renseignez vos identifiants MySQL.");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            PROPS.getProperty("db.url"),
            PROPS.getProperty("db.user"),
            PROPS.getProperty("db.password", ""));
    }
}
