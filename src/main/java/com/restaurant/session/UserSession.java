package com.restaurant.session;

import com.restaurant.model.User;

/** Utilisateur actuellement connecté. [KHAWLA] */
public final class UserSession {

    private static User currentUser;
    private static boolean demoMode;

    private UserSession() { }

    public static void login(User user) { currentUser = user; }
    public static void logout()         { currentUser = null; demoMode = false; }
    public static User getCurrentUser() { return currentUser; }
    public static boolean isLoggedIn()  { return currentUser != null; }

    /** Mode démo : base MySQL indisponible, l'interface utilise des données d'exemple. */
    public static boolean isDemoMode()          { return demoMode; }
    public static void setDemoMode(boolean demo) { demoMode = demo; }
}
