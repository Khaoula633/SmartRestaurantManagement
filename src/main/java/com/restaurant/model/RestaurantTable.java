package com.restaurant.model;

import com.restaurant.model.enums.TableStatus;

/** Table du restaurant (table tables_restaurant). [KHAWLA] */
public class RestaurantTable {
    private int id;
    private int numero;
    private int capacite;
    private TableStatus statut = TableStatus.LIBRE;

    public RestaurantTable() { }
    public RestaurantTable(int id, int numero, int capacite, TableStatus statut) {
        this.id = id; this.numero = numero; this.capacite = capacite; this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public TableStatus getStatut() { return statut; }
    public void setStatut(TableStatus statut) { this.statut = statut; }

    @Override public String toString() { return "Table " + numero + " (" + capacite + " places)"; }
}
