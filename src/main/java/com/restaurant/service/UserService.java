package com.restaurant.service;

import com.restaurant.dao.UserDAO;
import com.restaurant.model.User;
import com.restaurant.util.ValidationUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/** Gestion des comptes utilisateurs. [KHAWLA] */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public List<User> findAll() throws SQLException { return userDAO.findAll(); }

    public void create(User u, String plainPassword) throws SQLException {
        validate(u);
        if (!ValidationUtil.isNotBlank(plainPassword) || plainPassword.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        u.setMotDePasse(BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
        userDAO.insert(u);
    }

    /** plainPassword vide ou null = mot de passe inchangé. */
    public void update(User u, String plainPassword) throws SQLException {
        validate(u);
        boolean change = ValidationUtil.isNotBlank(plainPassword);
        if (change) {
            if (plainPassword.length() < 6) {
                throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
            }
            u.setMotDePasse(BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
        }
        userDAO.update(u, change);
    }

    /** Supprime l'utilisateur ; s'il est lié à des données (commandes...), il est désactivé à la place.
     *  @return true si supprimé, false si seulement désactivé */
    public boolean deleteOrDeactivate(User u) throws SQLException {
        try {
            userDAO.delete(u.getId());
            return true;
        } catch (SQLIntegrityConstraintViolationException linked) {
            userDAO.setActif(u.getId(), false);
            return false;
        }
    }

    private void validate(User u) {
        if (!ValidationUtil.isNotBlank(u.getNom()) || !ValidationUtil.isNotBlank(u.getPrenom())
                || !ValidationUtil.isNotBlank(u.getLogin())) {
            throw new IllegalArgumentException("Nom, prénom et identifiant sont obligatoires.");
        }
        if (u.getRole() == null) throw new IllegalArgumentException("Choisissez un rôle.");
    }

    public void register(User u, String plainPassword) throws SQLException {
        u.setRole(com.restaurant.model.enums.RoleType.SERVEUR);
        u.setActif(false);
        create(u, plainPassword);
    }
}
