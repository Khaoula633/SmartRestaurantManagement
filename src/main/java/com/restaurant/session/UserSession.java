package com.restaurant.session;

import com.restaurant.model.User;

/** Utilisateur actuellement connecté. [KHAWLA] */
public final class UserSession {

    private static User currentUser;

    private UserSession() { }

    public static void login(User user) { currentUser = user; }
    public static void logout()         { currentUser = null; }
    public static User getCurrentUser() { return currentUser; }
    public static boolean isLoggedIn()  { return currentUser != null; }
}
