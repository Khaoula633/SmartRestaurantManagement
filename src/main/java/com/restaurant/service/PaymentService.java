package com.restaurant.service;

import com.restaurant.dao.PaymentDAO;
import com.restaurant.model.Invoice;
import com.restaurant.model.Payment;
import com.restaurant.model.enums.PaymentMode;

import java.sql.SQLException;
import java.util.List;

/** Logique métier des paiements. [ABDELHADI] */
public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    public List<Payment> findByInvoiceId(int invoiceId) throws SQLException {
        return paymentDAO.findByInvoiceId(invoiceId);
    }

    public Payment processPayment(Invoice invoice, PaymentMode mode, double montantPaye) throws SQLException {
        if (montantPaye < invoice.getTotal()) {
            throw new IllegalArgumentException("Le montant payé est insuffisant.");
        }
        Payment payment = new Payment();
        payment.setFactureId(invoice.getId());
        payment.setMode(mode);
        payment.setMontantPaye(montantPaye);
        double monnaie = (mode == PaymentMode.ESPECES)
                ? Math.round((montantPaye - invoice.getTotal()) * 100.0) / 100.0
                : 0.0;
        payment.setMonnaieRendue(monnaie);

        paymentDAO.insert(payment);
        return payment;
    }
}