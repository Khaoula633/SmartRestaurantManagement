package com.restaurant.controller;

import com.restaurant.app.Navigation;
import com.restaurant.model.User;
import com.restaurant.service.UserService;
import com.restaurant.util.UiHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/** Inscription : crée un compte serveur inactif. [KHAWLA] */
public class RegisterController {

    @FXML private TextField prenomField, nomField, loginField;
    @FXML private PasswordField passwordField, confirmField;
    @FXML private Label errorLabel;
    @FXML private StackPane leftPane;

    @FXML
    private void initialize() {
        URL bg = getClass().getResource("/images/login.png");
        if (bg != null) {
            leftPane.setStyle("-fx-background-image: url('" + bg.toExternalForm() + "');"
                    + "-fx-background-size: cover; -fx-background-position: center;");
        }
    }

    @FXML
    private void onRegister() {
        if (!passwordField.getText().equals(confirmField.getText())) {
            error("Les deux mots de passe sont différents.");
            return;
        }
        User u = new User();
        u.setPrenom(prenomField.getText().trim());
        u.setNom(nomField.getText().trim());
        u.setLogin(loginField.getText().trim());
        try {
            new UserService().register(u, passwordField.getText());
            UiHelper.info("Inscription", "Compte créé. Demandez au gérant de l'activer.");
            Navigation.goTo("login");
        } catch (IllegalArgumentException e) {
            error(e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Cet identifiant est déjà utilisé.");
        } catch (SQLException | RuntimeException e) {
            error("Base indisponible : impossible de créer le compte.");
        }
    }

    @FXML
    private void onBack() { Navigation.goTo("login"); }

    private void error(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}