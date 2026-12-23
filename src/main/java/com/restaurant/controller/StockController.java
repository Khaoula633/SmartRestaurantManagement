package com.restaurant.controller;

import com.restaurant.model.Ingredient;
import com.restaurant.model.StockMovement;
import com.restaurant.model.Supplier;
import com.restaurant.service.*;
import com.restaurant.util.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Écran stock.fxml : entrées / pertes (F-72), alertes (F-73), historique (F-75).
 */
public class StockController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Bannière d'alerte
    @FXML private Label alertBanner;

    // Onglet "Mouvement"
    @FXML private ComboBox<Ingredient> ingredientCombo;
    @FXML private ComboBox<StockMovement.Type> typeCombo;
    @FXML private ComboBox<Supplier> supplierCombo;
    @FXML private TextField quantityField;
    @FXML private Label unitLabel;
    @FXML private TextField commentField;
    @FXML private TableView<Ingredient> stockTable;
    @FXML private TableColumn<Ingredient, String> sName, sStock, sUnit, sThreshold;

    // Onglet "Historique"
    @FXML private ComboBox<Ingredient> filterIngredient;
    @FXML private ComboBox<StockMovement.Type> filterType;
    @FXML private DatePicker filterFrom;
    @FXML private DatePicker filterTo;
    @FXML private TableView<StockMovement> historyTable;
    @FXML private TableColumn<StockMovement, String> hDate, hIngredient, hType, hQuantity, hSupplier, hComment;

    // Onglet "Alertes"
    @FXML private TableView<Ingredient> alertTable;
    @FXML private TableColumn<Ingredient, String> aName, aStock, aThreshold;

    private final StockService stockService = new StockService();
    private final IngredientService ingredientService = new IngredientService();
    private final SupplierService supplierService = new SupplierService();
    private final AlertService alertService = new AlertService();

    private final ObservableList<Ingredient> stockItems = FXCollections.observableArrayList();
    private final ObservableList<StockMovement> historyItems = FXCollections.observableArrayList();
    private final ObservableList<Ingredient> alertItems = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        StringConverter<StockMovement.Type> typeConv = new StringConverter<>() {
            @Override public String toString(StockMovement.Type t) { return t == null ? "" : t.getLabel(); }
            @Override public StockMovement.Type fromString(String s) { return null; }
        };
        typeCombo.setConverter(typeConv);
        typeCombo.getItems().setAll(StockMovement.Type.ENTREE, StockMovement.Type.PERTE);
        typeCombo.setValue(StockMovement.Type.ENTREE);
        typeCombo.valueProperty().addListener((o, a, t) -> {
            boolean entry = t == StockMovement.Type.ENTREE;
            supplierCombo.setDisable(!entry);
            if (!entry) supplierCombo.setValue(null);
        });
        filterType.setConverter(typeConv);
        filterType.getItems().setAll(StockMovement.Type.values());
        ingredientCombo.valueProperty().addListener((o, a, i) -> unitLabel.setText(i == null ? "" : i.getUnit()));

        sName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        sStock.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.fmt(c.getValue().getStockQuantity())));
        sUnit.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUnit()));
        sThreshold.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.fmt(c.getValue().getAlertThreshold())));
        stockTable.setItems(stockItems);
        stockTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Ingredient i, boolean empty) {
                super.updateItem(i, empty);
                getStyleClass().remove("low-stock-row");
                if (!empty && i != null && i.isLowStock()) getStyleClass().add("low-stock-row");
            }
        });

        hDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().format(DATE_FMT)));
        hIngredient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIngredientName()));
        hType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().getLabel()));
        hQuantity.setCellValueFactory(c -> new SimpleStringProperty(
                UiUtil.fmt(c.getValue().getQuantity()) + " " + c.getValue().getUnit()));
        hSupplier.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSupplierName()));
        hComment.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComment()));
        historyTable.setItems(historyItems);

        aName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        aStock.setCellValueFactory(c -> new SimpleStringProperty(
                UiUtil.fmt(c.getValue().getStockQuantity()) + " " + c.getValue().getUnit()));
        aThreshold.setCellValueFactory(c -> new SimpleStringProperty(
                UiUtil.fmt(c.getValue().getAlertThreshold()) + " " + c.getValue().getUnit()));
        alertTable.setItems(alertItems);

        reloadAll();
    }

    /** Recharge toutes les données de l'écran. */
    @FXML
    private void reloadAll() {
        try {
            List<Ingredient> ingredients = ingredientService.getAll();
            stockItems.setAll(ingredients);
            ingredientCombo.getItems().setAll(ingredients);
            filterIngredient.getItems().setAll(ingredients);
            List<Supplier> suppliers = supplierService.getAll();
            supplierCombo.getItems().setAll(suppliers);
            reloadAlerts();
            onFilter();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    private void reloadAlerts() throws ServiceException {
        alertItems.setAll(alertService.getLowStock());
        List<String> msgs = alertService.getMessages();
        boolean any = !msgs.isEmpty();
        alertBanner.setVisible(any);
        alertBanner.setManaged(any);
        alertBanner.setText("⚠ " + msgs.size() + " alerte(s) de stock : "
                + String.join("  |  ", msgs.stream().limit(3).toList()) + (msgs.size() > 3 ? "  ..." : ""));
    }

    @FXML
    private void onRegister() {
        Ingredient ing = ingredientCombo.getValue();
        StockMovement.Type type = typeCombo.getValue();
        if (ing == null) { UiUtil.info("Choisissez un ingrédient."); return; }
        try {
            BigDecimal q = UiUtil.parseDecimal(quantityField.getText(), "La quantité");
            if (type == StockMovement.Type.ENTREE) {
                Supplier s = supplierCombo.getValue();
                stockService.registerEntry(ing.getId(), s == null ? null : s.getId(), q,
                        UiUtil.currentUserId(), commentField.getText());
            } else {
                stockService.registerLoss(ing.getId(), q, UiUtil.currentUserId(), commentField.getText());
            }
            quantityField.clear();
            commentField.clear();
            reloadAll();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onFilter() {
        try {
            Ingredient ing = filterIngredient.getValue();
            historyItems.setAll(stockService.getHistory(
                    ing == null ? null : ing.getId(), filterType.getValue(),
                    filterFrom.getValue(), filterTo.getValue()));
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onResetFilter() {
        filterIngredient.setValue(null);
        filterType.setValue(null);
        filterFrom.setValue(null);
        filterTo.setValue(null);
        onFilter();
    }
}
