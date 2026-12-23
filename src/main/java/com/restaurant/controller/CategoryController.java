package com.restaurant.controller;

import com.restaurant.model.Category;
import com.restaurant.service.CategoryService;
import com.restaurant.service.ServiceException;
import com.restaurant.util.UiUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

/** Écran categories.fxml : gestion des catégories (F-20). */
public class CategoryController {

    @FXML private TableView<Category> table;
    @FXML private TableColumn<Category, String> colName;
    @FXML private TableColumn<Category, String> colDescription;
    @FXML private TextField nameField;
    @FXML private TextArea descriptionArea;

    private final CategoryService service = new CategoryService();
    private final ObservableList<Category> items = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        table.setItems(items);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                nameField.setText(sel.getName());
                descriptionArea.setText(sel.getDescription());
            }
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

    @FXML
    private void onAdd() {
        try {
            service.add(nameField.getText(), descriptionArea.getText());
            onClear();
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Category sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.info("Sélectionnez d'abord une catégorie dans le tableau."); return; }
        try {
            service.update(sel.getId(), nameField.getText(), descriptionArea.getText());
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Category sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.info("Sélectionnez d'abord une catégorie dans le tableau."); return; }
        if (!UiUtil.confirm("Supprimer la catégorie « " + sel.getName() + " » ?")) return;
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
        descriptionArea.clear();
    }
}
