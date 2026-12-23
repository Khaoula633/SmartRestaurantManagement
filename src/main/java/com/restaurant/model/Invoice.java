package com.restaurant.model;

import java.time.LocalDateTime;

/** Facture (table factures). [ABDELHADI] */
public class Invoice {
    private int id;
    private int commandeId;
    private int caissierId;
    private String caissierNom;
    private double sousTotal;
    private double tauxTva = 10.0;
    private double montantTva;
    private double remise;
    private double total;
    private LocalDateTime dateFacture;
    private String cheminPdf;

    public Invoice() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCommandeId() { return commandeId; }
    public void setCommandeId(int commandeId) { this.commandeId = commandeId; }

    public int getCaissierId() { return caissierId; }
    public void setCaissierId(int caissierId) { this.caissierId = caissierId; }

    public String getCaissierNom() { return caissierNom; }
    public void setCaissierNom(String caissierNom) { this.caissierNom = caissierNom; }

    public double getSousTotal() { return sousTotal; }
    public void setSousTotal(double sousTotal) { this.sousTotal = sousTotal; }

    public double getTauxTva() { return tauxTva; }
    public void setTauxTva(double tauxTva) { this.tauxTva = tauxTva; }

    public double getMontantTva() { return montantTva; }
    public void setMontantTva(double montantTva) { this.montantTva = montantTva; }

    public double getRemise() { return remise; }
    public void setRemise(double remise) { this.remise = remise; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public LocalDateTime getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDateTime dateFacture) { this.dateFacture = dateFacture; }

    public String getCheminPdf() { return cheminPdf; }
    public void setCheminPdf(String cheminPdf) { this.cheminPdf = cheminPdf; }

    public void computeTotals() {
        double ttc = Math.max(0, sousTotal - remise);
        double ht = ttc / (1.0 + tauxTva / 100.0);
        this.montantTva = Math.round((ttc - ht) * 100.0) / 100.0;
        this.total = Math.round(ttc * 100.0) / 100.0;
    }

    public String getDisplayNumber() {
        return String.format("FAC-%04d", id);
    }
}