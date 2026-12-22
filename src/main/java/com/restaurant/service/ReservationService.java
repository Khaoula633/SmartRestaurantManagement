package com.restaurant.service;

import com.restaurant.dao.ReservationDAO;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.Reservation;
import com.restaurant.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Gestion des réservations. [KHAWLA] */
public class ReservationService {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    public List<Reservation> findByDate(LocalDate date) throws SQLException {
        return reservationDAO.findByDate(date);
    }

    /** Valide puis enregistre. Lève IllegalArgumentException avec un message lisible si invalide. */
    public void create(Reservation r, RestaurantTable table) throws SQLException {
        if (!ValidationUtil.isNotBlank(r.getNomClient())) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (r.getTelephone() != null && !r.getTelephone().isBlank() && !ValidationUtil.isPhone(r.getTelephone())) {
            throw new IllegalArgumentException("Numéro de téléphone invalide.");
        }
        if (table == null) throw new IllegalArgumentException("Choisissez une table.");
        if (r.getNbPersonnes() <= 0 || r.getNbPersonnes() > table.getCapacite()) {
            throw new IllegalArgumentException("Nombre de personnes invalide (capacité de la table : "
                + table.getCapacite() + ").");
        }
        if (reservationDAO.countConflicts(table.getId(), r.getDateReservation()) > 0) {
            throw new IllegalArgumentException("Cette table est déjà réservée à ce créneau (±2 h).");
        }
        r.setTableId(table.getId());
        reservationDAO.insert(r);
    }

    public void cancel(int id) throws SQLException { reservationDAO.cancel(id); }
}
