package com.restaurant.controller;

import com.restaurant.model.Ingredient;
import com.restaurant.service.IngredientService;
import com.restaurant.service.ServiceException;
import com.restaurant.util.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;

/** Écran ingredients.fxml : gestion des ingrédients, unités, seuils (F-70). */
public class IngredientController {

    @FXML private TableView<Ingredient> table;
    @FXML private TableColumn<Ingredient, String> colName;
    @FXML private TableColumn<Ingredient, String> colUnit;
    @FXML private TableColumn<Ingredient, String> colStock;
    @FXML private TableColumn<Ingredient, String> colThreshold;
    @FXML private TableColumn<Ingredient, String> colState;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> unitCombo;
    @FXML private TextField thresholdField;
    @FXML private TextField initialStockField;

    private final IngredientService service = new IngredientService();
    private final ObservableList<Ingredient> items = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colUnit.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUnit()));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.fmt(c.getValue().getStockQuantity())));
        colThreshold.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.fmt(c.getValue().getAlertThreshold())));
        colState.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isLowStock() ? "⚠ Stock faible" : "OK"));
        unitCombo.getItems().addAll("kg", "g", "L", "ml", "pièce");
        table.setItems(items);

        // Lignes en alerte colorées
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Ingredient i, boolean empty) {
                super.updateItem(i, empty);
                getStyleClass().remove("low-stock-row");
                if (!empty && i != null && i.isLowStock()) getStyleClass().add("low-stock-row");
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((o, a, sel) -> {
            if (sel == null) return;
            nameField.setText(sel.getName());
            unitCombo.setValue(sel.getUnit());
            thresholdField.setText(UiUtil.fmt(sel.getAlertThreshold()));
            initialStockField.clear();
            initialStockField.setDisable(true); // la quantité se modifie via l'écran Stock
        });
        refresh();
    }

    private void refresh() {
        try {
            items.setAll(service.getAll());
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    private Ingredient readForm(int id) throws ServiceException {
        Ingredient i = new Ingredient();
        i.setId(id);
        i.setName(nameField.getText());
        i.setUnit(unitCombo.getEditor().getText() != null && !unitCombo.getEditor().getText().isBlank()
                ? unitCombo.getEditor().getText() : unitCombo.getValue());
        i.setAlertThreshold(UiUtil.parseDecimalOrZero(thresholdField.getText(), "Le seuil d'alerte"));
        return i;
    }

    @FXML
    private void onAdd() {
        try {
            BigDecimal initial = UiUtil.parseDecimalOrZero(initialStockField.getText(), "Le stock initial");
            service.create(readForm(0), initial, UiUtil.currentUserId());
            onClear();
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Ingredient sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.info("Sélectionnez d'abord un ingrédient dans le tableau."); return; }
        try {
            service.update(readForm(sel.getId()));
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Ingredient sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.info("Sélectionnez d'abord un ingrédient dans le tableau."); return; }
        if (!UiUtil.confirm("Supprimer l'ingrédient « " + sel.getName() + " » ?")) return;
        try {
            service.delete(sel.getId());
            onClear();
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onClear() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        unitCombo.setValue(null);
        unitCombo.getEditor().clear();
        thresholdField.clear();
        initialStockField.clear();
        initialStockField.setDisable(false);
    }
}
