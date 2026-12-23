package com.restaurant.controller;

import com.restaurant.model.Supplier;
import com.restaurant.service.ServiceException;
import com.restaurant.service.SupplierService;
import com.restaurant.util.UiUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

/** Écran suppliers.fxml : gestion des fournisseurs (F-74). */
public class SupplierController {

    @FXML private TableView<Supplier> table;
    @FXML private TableColumn<Supplier, String> colName;
    @FXML private TableColumn<Supplier, String> colPhone;
    @FXML private TableColumn<Supplier, String> colEmail;
    @FXML private TableColumn<Supplier, String> colAddress;
    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;

    private final SupplierService service = new SupplierService();
    private final ObservableList<Supplier> items = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        table.setItems(items);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            if (s == null) return;
            nameField.setText(s.getName());
            phoneField.setText(s.getPhone());
            emailField.setText(s.getEmail());
            addressField.setText(s.getAddress());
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

    private Supplier readForm(int id) {
        Supplier s = new Supplier();
        s.setId(id);
        s.setName(nameField.getText());
        s.setPhone(phoneField.getText());
        s.setEmail(emailField.getText());
        s.setAddress(addressField.getText());
        return s;
    }

    @FXML
    private void onAdd() {
        try {
            service.add(readForm(0));
            onClear();
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Supplier sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.info("Sélectionnez d'abord un fournisseur dans le tableau."); return; }
        try {
            service.update(readForm(sel.getId()));
            refresh();
        } catch (ServiceException e) {
            UiUtil.error(e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Supplier sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiUtil.info("Sélectionnez d'abord un fournisseur dans le tableau."); return; }
        if (!UiUtil.confirm("Supprimer le fournisseur « " + sel.getName() + " » ? "
                + "(l'historique des mouvements est conservé)")) return;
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
        phoneField.clear();
        emailField.clear();
        addressField.clear();
    }
}
