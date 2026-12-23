package com.restaurant.model;

import java.math.BigDecimal;

/** Ingrédient en stock (table SQL : ingredients). */
public class Ingredient {
    private int id;
    private String name;
    private String unit;
    private BigDecimal stockQuantity = BigDecimal.ZERO;
    private BigDecimal alertThreshold = BigDecimal.ZERO;

    public Ingredient() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(BigDecimal stockQuantity) { this.stockQuantity = stockQuantity; }
    public BigDecimal getAlertThreshold() { return alertThreshold; }
    public void setAlertThreshold(BigDecimal alertThreshold) { this.alertThreshold = alertThreshold; }

    /** Même règle que la vue SQL v_stock_faible : stock <= seuil. */
    public boolean isLowStock() {
        return stockQuantity != null && alertThreshold != null
                && stockQuantity.compareTo(alertThreshold) <= 0;
    }

    @Override
    public String toString() { return name + (unit == null ? "" : " (" + unit + ")"); }
}
