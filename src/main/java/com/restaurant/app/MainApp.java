package com.restaurant.app;

import javafx.application.Application;
import javafx.stage.Stage;

/** Point d'entrée de l'application. [KHAWLA] */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Smart Restaurant Management");
        Navigation.init(stage);
        Navigation.goTo("login");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
