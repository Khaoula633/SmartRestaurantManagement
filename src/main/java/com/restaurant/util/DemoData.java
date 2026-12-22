package com.restaurant.util;

import com.restaurant.model.RestaurantTable;
import com.restaurant.model.Reservation;
import com.restaurant.model.User;
import com.restaurant.model.enums.RoleType;
import com.restaurant.model.enums.TableStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Données d'exemple pour voir l'interface quand MySQL n'est pas disponible (mode démo).
 * [KHAWLA]
 */
public final class DemoData {

    private DemoData() { }

    public static final String[] MONTHS = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin"};
    public static final double[] SALES_THIS_YEAR = {4200, 6100, 5300, 8200, 7600, 9800};
    public static final double[] SALES_LAST_YEAR = {3500, 4300, 6000, 5100, 6500, 7200};

    public static List<User> users() {
        List<User> list = new ArrayList<>();
        list.add(user(1, "Khawla", "Admin", "khawla@email.com", RoleType.GERANT, true));
        list.add(user(2, "Wissal", "Chef", "wissal@email.com", RoleType.CUISINIER, true));
        list.add(user(3, "Abdelhadi", "Caissier", "abdelhadi@email.com", RoleType.CAISSIER, true));
        list.add(user(4, "Sara", "Benali", "sara@email.com", RoleType.SERVEUR, false));
        return list;
    }

    private static User user(int id, String prenom, String nom, String login, RoleType role, boolean actif) {
        User u = new User();
        u.setId(id); u.setPrenom(prenom); u.setNom(nom); u.setLogin(login); u.setRole(role); u.setActif(actif);
        return u;
    }

    private static final List<RestaurantTable> TABLES = buildTables();

    public static List<RestaurantTable> tables() { return TABLES; }

    private static List<RestaurantTable> buildTables() {
        TableStatus[] st = {TableStatus.LIBRE, TableStatus.OCCUPEE, TableStatus.LIBRE, TableStatus.RESERVEE,
            TableStatus.LIBRE, TableStatus.OCCUPEE, TableStatus.LIBRE, TableStatus.LIBRE,
            TableStatus.RESERVEE, TableStatus.LIBRE, TableStatus.OCCUPEE, TableStatus.LIBRE};
        int[] cap = {2, 4, 4, 6, 2, 4, 4, 6, 8, 2, 4, 4};
        List<RestaurantTable> list = new ArrayList<>();
        for (int i = 0; i < 12; i++) list.add(new RestaurantTable(i + 1, i + 1, cap[i], st[i]));
        return list;
    }

    /** Réservations d'exemple (mémoire), modifiables en mode démo. */
    private static final List<Reservation> RESERVATIONS = new ArrayList<>();
    static {
        LocalDate today = LocalDate.now();
        RESERVATIONS.add(res(1, "Ahmed Rahim", 4, today, 19, 0, 2));
        RESERVATIONS.add(res(2, "Sara Benali", 2, today, 20, 0, 1));
        RESERVATIONS.add(res(3, "Youssef Drissi", 6, today, 21, 0, 4));
    }

    private static Reservation res(int id, String nom, int nb, LocalDate d, int h, int m, int table) {
        Reservation r = new Reservation();
        r.setId(id); r.setNomClient(nom); r.setNbPersonnes(nb); r.setTableNumero(table); r.setTableId(table);
        r.setDateReservation(LocalDateTime.of(d, LocalTime.of(h, m)));
        return r;
    }

    public static List<Reservation> reservations(LocalDate date) {
        List<Reservation> list = new ArrayList<>();
        for (Reservation r : RESERVATIONS) {
            if (r.getDateReservation().toLocalDate().equals(date)) list.add(r);
        }
        list.sort((a, b) -> a.getDateReservation().compareTo(b.getDateReservation()));
        return list;
    }

    public static void addReservation(Reservation r) {
        r.setId(RESERVATIONS.size() + 1);
        RESERVATIONS.add(r);
    }

    public static Map<String, Integer> topDishes() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("Pizza Margherita", 245);
        m.put("Tagine Marocain", 189);
        m.put("Burger Gourmet", 176);
        return m;
    }

    public static Map<String, Integer> dishShare() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("Pizza", 35);
        m.put("Tagine", 30);
        m.put("Burger", 25);
        m.put("Autres", 10);
        return m;
    }

    public static String[][] recentActivity() {
        return new String[][] {
            {"🛒", "Nouvelle commande", "10:45"},
            {"✅", "Réservation confirmée", "10:40"},
            {"💳", "Paiement reçu", "10:35"}
        };
    }
}
