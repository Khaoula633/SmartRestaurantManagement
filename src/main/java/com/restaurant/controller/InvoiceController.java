package com.restaurant.controller;

import com.restaurant.model.Invoice;
import com.restaurant.service.InvoiceService;
import com.restaurant.session.UserSession;
import com.restaurant.util.UiHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/** Historique et export des factures. [ABDELHADI] */
public class InvoiceController {

    @FXML private TableView<Invoice> invoiceTable;
    @FXML private TableColumn<Invoice, String> colNumber;
    @FXML private TableColumn<Invoice, String> colOrder;
    @FXML private TableColumn<Invoice, String> colDate;
    @FXML private TableColumn<Invoice, String> colSubTotal;
    @FXML private TableColumn<Invoice, String> colTva;
    @FXML private TableColumn<Invoice, String> colTotal;

    private final InvoiceService invoiceService = new InvoiceService();
    private final ObservableList<Invoice> invoices = FXCollections.observableArrayList();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private void initialize() {
        colNumber.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDisplayNumber()));
        colOrder.setCellValueFactory(d -> new SimpleStringProperty(String.format("CMD-%03d", d.getValue().getCommandeId())));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateFacture() != null ? d.getValue().getDateFacture().format(fmt) : ""));
        colSubTotal.setCellValueFactory(d -> new SimpleStringProperty(UiHelper.money(d.getValue().getSousTotal())));
        colTva.setCellValueFactory(d -> new SimpleStringProperty(UiHelper.money(d.getValue().getMontantTva())));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(UiHelper.money(d.getValue().getTotal())));

        refresh();
    }

    @FXML
    private void refresh() {
        invoices.clear();
        if (!UserSession.isDemoMode()) {
            try {
                invoices.addAll(invoiceService.findAll());
            } catch (SQLException e) {
                UserSession.setDemoMode(true);
            }
        }
        invoiceTable.setItems(invoices);
    }
}