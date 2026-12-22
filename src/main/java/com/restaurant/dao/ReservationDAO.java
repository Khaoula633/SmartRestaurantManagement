package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table reservations. [KHAWLA] */
public class ReservationDAO {

    public List<Reservation> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT r.id, r.table_id, t.numero, r.nom_client, r.telephone, r.nb_personnes, "
                   + "r.date_reservation, r.statut FROM reservations r "
                   + "JOIN tables_restaurant t ON t.id = r.table_id "
                   + "WHERE DATE(r.date_reservation) = ? AND r.statut <> 'ANNULEE' "
                   + "ORDER BY r.date_reservation";
        List<Reservation> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation r = new Reservation();
                    r.setId(rs.getInt("id"));
                    r.setTableId(rs.getInt("table_id"));
                    r.setTableNumero(rs.getInt("numero"));
                    r.setNomClient(rs.getString("nom_client"));
                    r.setTelephone(rs.getString("telephone"));
                    r.setNbPersonnes(rs.getInt("nb_personnes"));
                    r.setDateReservation(rs.getTimestamp("date_reservation").toLocalDateTime());
                    r.setStatut(rs.getString("statut"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /** Nombre de réservations confirmées de la même table à moins de 2 h du créneau demandé. */
    public int countConflicts(int tableId, LocalDateTime dateTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE table_id = ? AND statut = 'CONFIRMEE' "
                   + "AND ABS(TIMESTAMPDIFF(MINUTE, date_reservation, ?)) < 120";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            ps.setTimestamp(2, Timestamp.valueOf(dateTime));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void insert(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservations (table_id, nom_client, telephone, nb_personnes, "
                   + "date_reservation, statut, cree_par) VALUES (?,?,?,?,?,'CONFIRMEE',?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getTableId());
            ps.setString(2, r.getNomClient());
            ps.setString(3, r.getTelephone());
            ps.setInt(4, r.getNbPersonnes());
            ps.setTimestamp(5, Timestamp.valueOf(r.getDateReservation()));
            if (r.getCreePar() == null) ps.setNull(6, java.sql.Types.INTEGER);
            else ps.setInt(6, r.getCreePar());
            ps.executeUpdate();
        }
    }

    public void cancel(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE reservations SET statut='ANNULEE' WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
