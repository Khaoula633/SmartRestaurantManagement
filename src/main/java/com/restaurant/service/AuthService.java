package com.restaurant.service;

import com.restaurant.dao.UserDAO;
import com.restaurant.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

/** Authentification (login + mot de passe haché BCrypt). [KHAWLA] */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /** Renvoie l'utilisateur si les identifiants sont corrects et le compte actif. */
    public Optional<User> authenticate(String login, String password) throws SQLException {
        if (login == null || password == null || login.isBlank() || password.isEmpty()) {
            return Optional.empty();
        }
        Optional<User> found = userDAO.findByLogin(login.trim());
        if (found.isEmpty() || !found.get().isActif()) return Optional.empty();
        try {
            return BCrypt.checkpw(password, found.get().getMotDePasse()) ? found : Optional.empty();
        } catch (IllegalArgumentException invalidHash) {
            return Optional.empty(); // hash invalide en base (ex. espace réservé non remplacé)
        }
    }
}
