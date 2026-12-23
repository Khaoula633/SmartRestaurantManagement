package com.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Mouvement de stock (table SQL : mouvements_stock). */
public class StockMovement {

    /** Même valeurs que l'ENUM SQL : ENTREE, PERTE, SORTIE. */
    public enum Type {
        ENTREE("Entrée"), PERTE("Perte"), SORTIE("Sortie (commande)");

        private final String label;
        Type(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private int id;
    private int ingredientId;
    private Integer supplierId;
    private Integer userId;
    private Type type;
    private BigDecimal quantity;
    private LocalDateTime date;
    private String comment;
    private String ingredientName; // affichage
    private String unit;           // affichage
    private String supplierName;   // affichage

    public StockMovement() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
    public Integer getSupplierId() { return supplierId; }
    public void setSupplierId(Integer supplierId) { this.supplierId = supplierId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
}
