package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.User;
import com.restaurant.model.enums.RoleType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Accès à la table utilisateurs (jointure avec roles). [KHAWLA] */
public class UserDAO {

    private static final String SELECT =
        "SELECT u.id, u.nom, u.prenom, u.login, u.mot_de_passe, u.actif, r.nom AS role "
        + "FROM utilisateurs u JOIN roles r ON r.id = u.role_id ";

    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY u.nom, u.prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Optional<User> findByLogin(String login) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE u.login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO utilisateurs (nom, prenom, login, mot_de_passe, role_id, actif) "
                   + "VALUES (?, ?, ?, ?, (SELECT id FROM roles WHERE nom = ?), ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getLogin());
            ps.setString(4, u.getMotDePasse());
            ps.setString(5, u.getRole().name());
            ps.setBoolean(6, u.isActif());
            ps.executeUpdate();
        }
    }

    /** Met à jour l'utilisateur. Le mot de passe n'est modifié que si changePassword = true. */
    public void update(User u, boolean changePassword) throws SQLException {
        String sql = "UPDATE utilisateurs SET nom=?, prenom=?, login=?, "
                   + "role_id=(SELECT id FROM roles WHERE nom = ?), actif=?"
                   + (changePassword ? ", mot_de_passe=?" : "") + " WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getNom());
            ps.setString(i++, u.getPrenom());
            ps.setString(i++, u.getLogin());
            ps.setString(i++, u.getRole().name());
            ps.setBoolean(i++, u.isActif());
            if (changePassword) ps.setString(i++, u.getMotDePasse());
            ps.setInt(i, u.getId());
            ps.executeUpdate();
        }
    }

    public void setActif(int id, boolean actif) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE utilisateurs SET actif=? WHERE id=?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM utilisateurs WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setActif(rs.getBoolean("actif"));
        u.setRole(RoleType.valueOf(rs.getString("role")));
        return u;
    }
}
