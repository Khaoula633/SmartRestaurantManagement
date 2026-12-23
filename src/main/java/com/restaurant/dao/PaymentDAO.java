package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Payment;
import com.restaurant.model.enums.PaymentMode;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table paiements. [ABDELHADI] */
public class PaymentDAO {

    public List<Payment> findByInvoiceId(int invoiceId) throws SQLException {
        String sql = "SELECT id, facture_id, mode, montant_paye, monnaie_rendue, date_paiement FROM paiements WHERE facture_id = ?";
        List<Payment> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("id"));
                    p.setFactureId(rs.getInt("facture_id"));
                    p.setMode(PaymentMode.valueOf(rs.getString("mode")));
                    p.setMontantPaye(rs.getDouble("montant_paye"));
                    p.setMonnaieRendue(rs.getDouble("monnaie_rendue"));
                    Timestamp ts = rs.getTimestamp("date_paiement");
                    if (ts != null) p.setDatePaiement(ts.toLocalDateTime());
                    list.add(p);
                }
            }
        }
        return list;
    }

    public int insert(Payment payment) throws SQLException {
        String sql = "INSERT INTO paiements (facture_id, mode, montant_paye, monnaie_rendue) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getFactureId());
            ps.setString(2, payment.getMode().name());
            ps.setDouble(3, payment.getMontantPaye());
            ps.setDouble(4, payment.getMonnaieRendue());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    payment.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Échec de l'enregistrement du paiement.");
    }
}