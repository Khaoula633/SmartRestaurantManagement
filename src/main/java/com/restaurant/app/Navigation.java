package com.restaurant.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Navigation entre les écrans.
 * Usage : Navigation.goTo("dashboard") charge /fxml/dashboard.fxml
 * [KHAWLA]
 */
public final class Navigation {

    private static Stage stage;

    private Navigation() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void goTo(String fxmlName) {
        try {
            URL url = Navigation.class.getResource("/fxml/" + fxmlName + ".fxml");
            if (url == null) {
                throw new IOException("Fichier FXML introuvable : /fxml/" + fxmlName + ".fxml");
            }
            Parent root = FXMLLoader.load(url);
            Scene scene = new Scene(root, 1200, 750);
            URL css = Navigation.class.getResource("/css/style.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            throw new RuntimeException("Erreur de navigation vers " + fxmlName, e);
        }
    }
}
