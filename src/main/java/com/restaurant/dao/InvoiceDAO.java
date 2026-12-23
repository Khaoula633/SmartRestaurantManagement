package com.restaurant.dao;

import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Invoice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table factures. [ABDELHADI] */
public class InvoiceDAO {

    public List<Invoice> findAll() throws SQLException {
        String sql = """
            SELECT f.id, f.commande_id, f.caissier_id, CONCAT(u.prenom, ' ', u.nom) AS caissier_nom,
                   f.sous_total, f.taux_tva, f.montant_tva, f.remise, f.total,
                   f.date_facture, f.chemin_pdf
            FROM factures f
            JOIN utilisateurs u ON u.id = f.caissier_id
            ORDER BY f.date_facture DESC
            """;
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapInvoice(rs));
        }
        return list;
    }

    public Invoice findByOrderId(int orderId) throws SQLException {
        String sql = """
            SELECT f.id, f.commande_id, f.caissier_id, CONCAT(u.prenom, ' ', u.nom) AS caissier_nom,
                   f.sous_total, f.taux_tva, f.montant_tva, f.remise, f.total,
                   f.date_facture, f.chemin_pdf
            FROM factures f
            JOIN utilisateurs u ON u.id = f.caissier_id
            WHERE f.commande_id = ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapInvoice(rs);
            }
        }
        return null;
    }

    public int insert(Invoice invoice) throws SQLException {
        String sql = """
            INSERT INTO factures (commande_id, caissier_id, sous_total, taux_tva, montant_tva, remise, total, chemin_pdf)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, invoice.getCommandeId());
            ps.setInt(2, invoice.getCaissierId());
            ps.setDouble(3, invoice.getSousTotal());
            ps.setDouble(4, invoice.getTauxTva());
            ps.setDouble(5, invoice.getMontantTva());
            ps.setDouble(6, invoice.getRemise());
            ps.setDouble(7, invoice.getTotal());
            ps.setString(8, invoice.getCheminPdf());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    invoice.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Échec de la création de la facture.");
    }

    public void updatePdfPath(int invoiceId, String pdfPath) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE factures SET chemin_pdf = ? WHERE id = ?")) {
            ps.setString(1, pdfPath);
            ps.setInt(2, invoiceId);
            ps.executeUpdate();
        }
    }

    private Invoice mapInvoice(ResultSet rs) throws SQLException {
        Invoice f = new Invoice();
        f.setId(rs.getInt("id"));
        f.setCommandeId(rs.getInt("commande_id"));
        f.setCaissierId(rs.getInt("caissier_id"));
        f.setCaissierNom(rs.getString("caissier_nom"));
        f.setSousTotal(rs.getDouble("sous_total"));
        f.setTauxTva(rs.getDouble("taux_tva"));
        f.setMontantTva(rs.getDouble("montant_tva"));
        f.setRemise(rs.getDouble("remise"));
        f.setTotal(rs.getDouble("total"));
        Timestamp ts = rs.getTimestamp("date_facture");
        if (ts != null) f.setDateFacture(ts.toLocalDateTime());
        f.setCheminPdf(rs.getString("chemin_pdf"));
        return f;
    }
}