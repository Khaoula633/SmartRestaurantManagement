package com.restaurant.model;

import java.time.LocalDateTime;

/** Réservation (table reservations). [KHAWLA] */
public class Reservation {
    private int id;
    private int tableId;
    private int tableNumero;      // numéro affiché (jointure avec tables_restaurant)
    private String nomClient;
    private String telephone;
    private int nbPersonnes;
    private LocalDateTime dateReservation;
    private String statut = "CONFIRMEE";
    private Integer creePar;

    public Reservation() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTableId() { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }
    public int getTableNumero() { return tableNumero; }
    public void setTableNumero(int tableNumero) { this.tableNumero = tableNumero; }
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public int getNbPersonnes() { return nbPersonnes; }
    public void setNbPersonnes(int nbPersonnes) { this.nbPersonnes = nbPersonnes; }
    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime d) { this.dateReservation = d; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Integer getCreePar() { return creePar; }
    public void setCreePar(Integer creePar) { this.creePar = creePar; }
}
