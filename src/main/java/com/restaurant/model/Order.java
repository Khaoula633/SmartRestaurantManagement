package com.restaurant.model;

import com.restaurant.model.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Commande client (table commandes). [ABDELHADI] */
public class Order {
    private int id;
    private int tableId;
    private int tableNumero;
    private int serveurId;
    private String serveurNom;
    private OrderStatus statut = OrderStatus.EN_ATTENTE;
    private double total;
    private LocalDateTime dateCreation;
    private List<OrderItem> items = new ArrayList<>();

    public Order() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTableId() { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }

    public int getTableNumero() { return tableNumero; }
    public void setTableNumero(int tableNumero) { this.tableNumero = tableNumero; }

    public int getServeurId() { return serveurId; }
    public void setServeurId(int serveurId) { this.serveurId = serveurId; }

    public String getServeurNom() { return serveurNom; }
    public void setServeurNom(String serveurNom) { this.serveurNom = serveurNom; }

    public OrderStatus getStatut() { return statut; }
    public void setStatut(OrderStatus statut) { this.statut = statut; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public void recalculateTotal() {
        this.total = items.stream()
                .mapToDouble(OrderItem::getLineTotal)
                .sum();
    }

    public String getDisplayCode() {
        return String.format("CMD-%03d", id);
    }

    @Override
    public String toString() {
        return getDisplayCode() + " - Table " + tableNumero + " (" + total + " DH)";
    }
}