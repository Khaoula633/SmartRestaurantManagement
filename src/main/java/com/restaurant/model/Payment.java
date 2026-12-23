package com.restaurant.model;

import com.restaurant.model.enums.PaymentMode;
import java.time.LocalDateTime;

/** Paiement d'une facture (table paiements). [ABDELHADI] */
public class Payment {
    private int id;
    private int factureId;
    private PaymentMode mode;
    private double montantPaye;
    private double monnaieRendue;
    private LocalDateTime datePaiement;

    public Payment() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFactureId() { return factureId; }
    public void setFactureId(int factureId) { this.factureId = factureId; }

    public PaymentMode getMode() { return mode; }
    public void setMode(PaymentMode mode) { this.mode = mode; }

    public double getMontantPaye() { return montantPaye; }
    public void setMontantPaye(double montantPaye) { this.montantPaye = montantPaye; }

    public double getMonnaieRendue() { return monnaieRendue; }
    public void setMonnaieRendue(double monnaieRendue) { this.monnaieRendue = monnaieRendue; }

    public LocalDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }
}