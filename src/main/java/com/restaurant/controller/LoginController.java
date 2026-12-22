package com.restaurant.controller;

import com.restaurant.app.Navigation;
import com.restaurant.model.User;
import com.restaurant.model.enums.RoleType;
import com.restaurant.service.AuthService;
import com.restaurant.session.UserSession;
import com.restaurant.util.UiHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;

/** Écran de connexion. [KHAWLA] */
public class LoginController {

    @FXML private StackPane leftPane;
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visibleField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        // Photo de fond optionnelle : déposer background.jpg dans src/main/resources/images/
        visibleField.textProperty().bindBidirectional(passwordField.textProperty());
        URL bg = getClass().getResource("/images/login.png");
        if (bg != null) {
            leftPane.setStyle("-fx-background-image: url('" + bg.toExternalForm() + "');"
                + "-fx-background-size: cover; -fx-background-position: center;");
        }
    }

    @FXML
    private void onTogglePassword() {
        visibleField.setVisible(!visibleField.isVisible());
        passwordField.setVisible(!visibleField.isVisible());
    }

    @FXML
    private void onSignUp() { UiHelper.info("Inscription", "Les comptes sont créés par le gérant."); }

    @FXML
    private void onGoogle() { UiHelper.info("Google", "La connexion Google n'est pas encore disponible."); }

    @FXML
    private void onLogin() {
        String login = loginField.getText();
        String password = passwordField.getText();
        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            showError("Saisissez votre identifiant et votre mot de passe.");
            return;
        }
        try {
            Optional<User> user = authService.authenticate(login, password);
            if (user.isPresent()) {
                UserSession.setDemoMode(false);
                UserSession.login(user.get());
                Navigation.goTo("dashboard");
            } else {
                showError("Identifiant ou mot de passe incorrect.");
            }
        } catch (SQLException | RuntimeException | LinkageError dbUnavailable) {
            // Base MySQL indisponible (db.properties absent, serveur arrêté...) : mode démo
            User demo = new User();
            demo.setId(0);
            demo.setPrenom("Khawla");
            demo.setNom("Admin");
            demo.setLogin(login.trim());
            demo.setRole(RoleType.GERANT);
            UserSession.login(demo);
            UserSession.setDemoMode(true);
            Navigation.goTo("dashboard");
        }
    }

    @FXML
    private void onForgotPassword() {
        UiHelper.info("Mot de passe oublié", "Contactez le gérant pour réinitialiser votre mot de passe.");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
