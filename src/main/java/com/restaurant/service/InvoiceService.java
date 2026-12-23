package com.restaurant.service;

import com.restaurant.dao.InvoiceDAO;
import com.restaurant.model.Invoice;
import com.restaurant.model.Order;

import java.sql.SQLException;
import java.util.List;

/** Logique métier de la facturation. [ABDELHADI] */
public class InvoiceService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    public List<Invoice> findAll() throws SQLException {
        return invoiceDAO.findAll();
    }

    public Invoice findByOrderId(int orderId) throws SQLException {
        return invoiceDAO.findByOrderId(orderId);
    }

    public Invoice createInvoice(Order order, int caissierId, double remise) throws SQLException {
        if (remise < 0) {
            throw new IllegalArgumentException("La remise ne peut pas être négative.");
        }
        Invoice existing = invoiceDAO.findByOrderId(order.getId());
        if (existing != null) {
            return existing;
        }
        Invoice invoice = new Invoice();
        invoice.setCommandeId(order.getId());
        invoice.setCaissierId(caissierId);
        invoice.setSousTotal(order.getTotal());
        invoice.setTauxTva(10.0);
        invoice.setRemise(remise);
        invoice.computeTotals();

        invoiceDAO.insert(invoice);
        return invoice;
    }

    public void attachPdfPath(Invoice invoice, String path) throws SQLException {
        invoiceDAO.updatePdfPath(invoice.getId(), path);
        invoice.setCheminPdf(path);
    }
}