package com.restaurant.controller;

import com.restaurant.model.Dish;
import com.restaurant.model.Ingredient;
import com.restaurant.model.Recipe;
import com.restaurant.service.*;
import com.restaurant.util.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;

/** Écran recipes.fxml : associer des ingrédients (et quantités par portion) à un plat (F-24). */
public class RecipeController {

    @FXML private ComboBox<Dish> dishCombo;
    @FXML private TableView<Recipe> table;
    @FXML private TableColumn<Recipe, String> colIngredient;
    @FXML private TableColumn<Recipe, String> colQuantity;
    @FXML private TableColumn<Recipe, String> colUnit;
    @FXML private ComboBox<Ingredient> ingredientCombo;
    @FXML private TextField quantityField;
    @FXML private Label unitLabel;
    @FXML private Label statusLabel;

    private final DishService dishService = new DishService();
    private final IngredientService ingredientService = new IngredientService();
    private final RecipeService recipeService = new RecipeService();
    private final StockService stockService = new StockService();
    private final ObservableList<Recipe> items = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colIngredient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIngredientName()));
        colQuantity.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.fmt(c.getValue().getQuantity())));
        colUnit.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUnit()));
        table.setItems(items);

        dishCombo.valueProperty().addListener((o, a, b) -> loadRecipe());
        ingredientCombo.valueProperty().addListener((o, a, b) ->
                unitLabel.setText(b == null ? "" : b.getUnit()));
        table.getSelectionModel().selectedItemProperty().addListener((o, a, sel) -> {
            if (sel == null) return;
            ingredientCombo.getItems().stream()
                    .filter(i -> i.getId() == sel.getIngredientId()).findFirst()
                    .ifPresent(ingredientCombo::setValue);
            quantityField.setText(UiUtil.fmt(sel.getQuantity()));
        });
        reloadLists();
    }

    /** Recharge les listes de plats et d'ingrédients (utile si d'autres écrans les ont modifiées). */
    @FXML
    private void reloadLists() {
        try {
            Dish keepDish = dishCombo.getValue();
            dishCombo.getItems().setAll(dishService.getAll());
            if (keepDish != null) {
                dishCombo.getItems().stream().filter(d -> d.getId() == keepDish.getId()).findFirst().ifPresent(dishCombo::setValue);
            }
            ingredientCombo.getItems().setAll(ingredientService.getAll());
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    private void loadRecipe() {
        Dish dish = dishCombo.getValue();
        if (dish == null) { items.clear(); statusLabel.setText(""); return; }
        try {
            items.setAll(recipeService.getRecipe(dish.getId()));
            updateStatus(dish);
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    private void updateStatus(Dish dish) throws ServiceException {
        if (items.isEmpty()) {
            statusLabel.setText("Aucune recette définie : le stock ne sera pas décrémenté pour ce plat.");
            statusLabel.getStyleClass().setAll("muted");
            return;
        }
        var missing = stockService.checkDishStock(dish.getId(), 1);
        if (missing.isEmpty()) {
            statusLabel.setText("✔ Stock suffisant pour préparer ce plat.");
            statusLabel.getStyleClass().setAll("status-ok");
        } else {
            statusLabel.setText("⚠ Stock insuffisant : " + String.join(", ", missing));
            statusLabel.getStyleClass().setAll("status-warn");
        }
    }

    @FXML
    private void onSave() {
        Dish dish = dishCombo.getValue();
        Ingredient ing = ingredientCombo.getValue();
        if (dish == null) { UiUtil.info("Choisissez d'abord un plat."); return; }
        if (ing == null) { UiUtil.info("Choisissez un ingrédient."); return; }
        try {
            BigDecimal q = UiUtil.parseDecimal(quantityField.getText(), "La quantité");
            recipeService.addOrUpdate(dish.getId(), ing.getId(), q);
            loadRecipe();
            quantityField.clear();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onRemove() {
        Dish dish = dishCombo.getValue();
        Recipe sel = table.getSelectionModel().getSelectedItem();
        if (dish == null || sel == null) { UiUtil.info("Sélectionnez une ligne de la recette."); return; }
        if (!UiUtil.confirm("Retirer « " + sel.getIngredientName() + " » de la recette ?")) return;
        try {
            recipeService.remove(dish.getId(), sel.getIngredientId());
            loadRecipe();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }
}
