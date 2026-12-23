package com.restaurant.model;

import java.math.BigDecimal;

/** Une ligne de recette : quantité d'un ingrédient pour UNE portion d'un plat (table SQL : recettes). */
public class Recipe {
    private int dishId;
    private int ingredientId;
    private BigDecimal quantity;
    private String ingredientName; // affichage
    private String unit;           // affichage

    public Recipe() {}

    public Recipe(int dishId, int ingredientId, BigDecimal quantity) {
        this.dishId = dishId;
        this.ingredientId = ingredientId;
        this.quantity = quantity;
    }

    public int getDishId() { return dishId; }
    public void setDishId(int dishId) { this.dishId = dishId; }
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
