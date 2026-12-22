package com.restaurant.util;

import com.restaurant.model.enums.RoleType;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.util.Locale;
import java.util.Optional;

/** Petits utilitaires d'interface partagés par les écrans de Khawla. [KHAWLA] */
public final class UiHelper {

    private static final String[] AVATAR_COLORS = {"", "avatar-blue", "avatar-green", "avatar-purple"};
    public static final String[] MONTHS_FR =
        {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};

    private UiHelper() { }

    public static Label badge(String text, String styleClass) {
        Label l = new Label(text);
        l.getStyleClass().addAll("badge", styleClass);
        return l;
    }

    public static Label avatar(String initials, int colorIndex) {
        Label l = new Label(initials);
        l.getStyleClass().add("avatar");
        String color = AVATAR_COLORS[Math.floorMod(colorIndex, AVATAR_COLORS.length)];
        if (!color.isEmpty()) l.getStyleClass().add(color);
        return l;
    }

    public static String initials(String prenom, String nom) {
        String a = prenom == null || prenom.isBlank() ? "" : prenom.substring(0, 1);
        String b = nom == null || nom.isBlank() ? "" : nom.substring(0, 1);
        String r = (a + b).toUpperCase();
        return r.isEmpty() ? "?" : r;
    }

    /** 12850 -> "12 850 DH" */
    public static String money(double v) {
        return String.format(Locale.US, "%,.0f", v).replace(',', ' ') + " DH";
    }

    public static String number(long v) {
        return String.format(Locale.US, "%,d", v).replace(',', ' ');
    }

    public static String roleLabel(RoleType r) {
        if (r == null) return "";
        switch (r) {
            case GERANT:    return "Gérant";
            case SERVEUR:   return "Serveur";
            case CUISINIER: return "Chef";
            case CAISSIER:  return "Caissier";
            default:        return r.name();
        }
    }

    public static void error(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void info(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirm(String title, String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setTitle(title);
        a.setHeaderText(null);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }
}
