package com.restaurant.app;

import com.restaurant.controller.MainLayoutController;
import com.restaurant.session.AccessControl;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Navigation entre les écrans.
 *  - Navigation.goTo("login")     : écran de connexion (plein écran)
 *  - Navigation.goTo("dashboard") : charge /fxml/dashboard.fxml dans le cadre commun (sidebar + barre du haut)
 * [KHAWLA]
 */
public final class Navigation {

    private static final String[] STYLESHEETS = {"style", "sidebar", "buttons", "tables", "theme"};

    private static Stage stage;
    private static Scene scene;
    private static Parent layoutRoot;
    private static MainLayoutController layout;

    private Navigation() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void goTo(String fxmlName) {
        if ("login".equals(fxmlName) || "register".equals(fxmlName)) {
            layout = null;
            layoutRoot = null;
            setRoot(loadFxml(fxmlName));
            return;
        }
        if (!AccessControl.canAccess(fxmlName)) {
            return; // page interdite pour ce rôle
        }
        if (layout == null) {
            try {
                FXMLLoader loader = new FXMLLoader(resource("layout"));
                layoutRoot = loader.load();
                layout = loader.getController();
            } catch (IOException e) {
                throw new RuntimeException("Erreur de chargement de layout.fxml", e);
            }
            setRoot(layoutRoot);
        }
        layout.show(fxmlName);
    }

    /** Charge le contenu d'une page ; renvoie un message « à venir » si le FXML est absent. */
    public static Parent loadPage(String fxmlName) {
        URL url = Navigation.class.getResource("/fxml/" + fxmlName + ".fxml");
        if (url == null) {
            Label label = new Label("Page « " + fxmlName + " » : à venir");
            label.getStyleClass().add("placeholder");
            StackPane pane = new StackPane(label);
            pane.setAlignment(Pos.CENTER);
            return pane;
        }
        return loadFxml(fxmlName);
    }

    private static URL resource(String fxmlName) throws IOException {
        URL url = Navigation.class.getResource("/fxml/" + fxmlName + ".fxml");
        if (url == null) {
            throw new IOException("Fichier FXML introuvable : /fxml/" + fxmlName + ".fxml");
        }
        return url;
    }

    private static Parent loadFxml(String fxmlName) {
        try {
            return FXMLLoader.load(resource(fxmlName));
        } catch (IOException e) {
            throw new RuntimeException("Erreur de navigation vers " + fxmlName, e);
        }
    }

    private static void setRoot(Parent root) {
        if (scene == null) {
            scene = new Scene(root, 1280, 780);
            for (String css : STYLESHEETS) {
                URL url = Navigation.class.getResource("/css/" + css + ".css");
                if (url != null) scene.getStylesheets().add(url.toExternalForm());
            }
            stage.setScene(scene);
            stage.setMinWidth(1000);
            stage.setMinHeight(640);
        } else {
            scene.setRoot(root);
        }
    }
}