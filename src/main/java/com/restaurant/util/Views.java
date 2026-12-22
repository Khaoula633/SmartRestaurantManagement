package com.restaurant.util;

import javafx.scene.control.Label;
import javafx.scene.image.*;
import javafx.scene.layout.*;

/** Éléments communs aux écrans de la maquette. */
public final class Views {
    private Views() { }
    public static Label label(String text, String style) {
        Label l = new Label(text);
        l.getStyleClass().add(style);
        return l;
    }
    public static VBox title(String title, String sub) {
        return new VBox(2, label(title, "page-title"), label(sub, "muted"));
    }
    public static ImageView dish(String name, double width) {
        ImageView v = new ImageView(new Image(Views.class.getResource("/images/maquette/" + name + ".png").toExternalForm()));
        v.setFitWidth(width);
        v.setPreserveRatio(true);
        return v;
    }
    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
