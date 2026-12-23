package com.restaurant.model;

/** Ligne de commande (table lignes_commande). [ABDELHADI] */
public class OrderItem {
    private int id;
    private int commandeId;
    private int platId;
    private String platNom;
    private int quantite;
    private double prixUnitaire;
    private String remarque;

    public OrderItem() { }

    public OrderItem(int platId, String platNom, int quantite, double prixUnitaire, String remarque) {
        this.platId = platId;
        this.platNom = platNom;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.remarque = remarque;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCommandeId() { return commandeId; }
    public void setCommandeId(int commandeId) { this.commandeId = commandeId; }

    public int getPlatId() { return platId; }
    public void setPlatId(int platId) { this.platId = platId; }

    public String getPlatNom() { return platNom; }
    public void setPlatNom(String platNom) { this.platNom = platNom; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public String getRemarque() { return remarque; }
    public void setRemarque(String remarque) { this.remarque = remarque; }

    public double getLineTotal() {
        return quantite * prixUnitaire;
    }
}