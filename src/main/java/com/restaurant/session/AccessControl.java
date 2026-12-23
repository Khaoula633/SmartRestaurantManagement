package com.restaurant.session;

import com.restaurant.model.User;
import com.restaurant.model.enums.RoleType;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.restaurant.model.enums.RoleType.*;

/** Droits d'accès par rôle. Seul endroit à modifier pour changer qui voit quoi. */
public final class AccessControl {

    private AccessControl() { }

    /** Page (id du bouton de la sidebar) -> rôles autorisés. Le gérant (admin) a accès à tout. */
    private static final Map<String, Set<RoleType>> ACCESS = Map.ofEntries(
            Map.entry("dashboard",    EnumSet.of(GERANT, SERVEUR, CAISSIER)),
            Map.entry("users",        EnumSet.of(GERANT)),
            Map.entry("tables",       EnumSet.of(GERANT, SERVEUR)),
            Map.entry("reservations", EnumSet.of(GERANT, SERVEUR)),
            Map.entry("menu",         EnumSet.of(GERANT, SERVEUR, CUISINIER)),
            Map.entry("stock",        EnumSet.of(GERANT, CUISINIER)),
            Map.entry("orders",       EnumSet.of(GERANT, SERVEUR, CAISSIER)),
            Map.entry("kitchen",      EnumSet.of(GERANT, CUISINIER)),
            Map.entry("cashier",      EnumSet.of(GERANT, CAISSIER)),
            Map.entry("statistics",   EnumSet.of(GERANT)),
            Map.entry("settings",     EnumSet.of(GERANT)));

    /** Sous-pages sans bouton propre : elles suivent les droits de leur section. */
    private static final Map<String, String> PARENT = Map.of(
            "floorplan",   "tables",
            "categories",  "menu",
            "recipes",     "menu",
            "ingredients", "stock",
            "suppliers",   "stock",
            "invoice",     "cashier");

    public static String section(String page) {
        return PARENT.getOrDefault(page, page);
    }

    public static boolean canAccess(RoleType role, String page) {
        return role != null && ACCESS.getOrDefault(section(page), Set.of()).contains(role);
    }

    /** false = consultation seule (ou aucun accès). */
    public static boolean canEdit(RoleType role, String page) {
        if (!canAccess(role, page)) return false;
        String s = section(page);
        if ("menu".equals(s))   return role == GERANT;
        if ("orders".equals(s)) return role != CAISSIER;
        return true;
    }

    public static boolean canAccess(String page) { return canAccess(currentRole(), page); }

    public static boolean canEdit(String page)   { return canEdit(currentRole(), page); }

    /** Page ouverte après la connexion. */
    public static String homePage(RoleType role) {
        return role == CUISINIER ? "kitchen" : "dashboard";
    }

    private static RoleType currentRole() {
        User user = UserSession.getCurrentUser();
        return user == null ? null : user.getRole();
    }
}