package com.restaurant.util;

import com.restaurant.service.ServiceException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.math.BigDecimal;

/** Petits utilitaires d'interface partagés par les contrôleurs de Wissal. */
public final class UiUtil {

    private UiUtil() {}

    public static void info(String message) { show(Alert.AlertType.INFORMATION, "Information", message); }

    public static void error(String message) { show(Alert.AlertType.ERROR, "Erreur", message); }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert a = new Alert(type, message, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmation");
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    /** Lit un nombre décimal ; accepte la virgule (« 2,5 »). Champ obligatoire. */
    public static BigDecimal parseDecimal(String text, String fieldName) throws ServiceException {
        if (text == null || text.isBlank()) throw new ServiceException(fieldName + " est obligatoire.");
        try {
            return new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ServiceException(fieldName + " doit être un nombre (ex. 2.5).");
        }
    }

    /** Comme parseDecimal, mais un champ vide donne 0. */
    public static BigDecimal parseDecimalOrZero(String text, String fieldName) throws ServiceException {
        return text == null || text.isBlank() ? BigDecimal.ZERO : parseDecimal(text, fieldName);
    }

    /** Affichage compact d'un nombre : 2.50 → "2.5", 3.00 → "3". */
    public static String fmt(BigDecimal v) {
        return v == null ? "" : v.stripTrailingZeros().toPlainString();
    }

    /** Id de l'utilisateur connecté (UserSession de Khawla), ou null s'il n'y en a pas. */
    public static Integer currentUserId() {
        try {
            Object user = com.restaurant.session.UserSession.getCurrentUser();
            if (user == null) return null;
            Object id = user.getClass().getMethod("getId").invoke(user);
            return id instanceof Number ? ((Number) id).intValue() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
