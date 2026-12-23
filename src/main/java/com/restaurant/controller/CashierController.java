package com.restaurant.controller;

import com.restaurant.model.Invoice;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Payment;
import com.restaurant.model.enums.PaymentMode;
import com.restaurant.service.InvoiceService;
import com.restaurant.service.OrderService;
import com.restaurant.service.PaymentService;
import com.restaurant.session.UserSession;
import com.restaurant.util.PDFGenerator;
import com.restaurant.util.UiHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

/** Interface Caisse. [ABDELHADI] */
public class CashierController {

    @FXML private ListView<Order> cartList;
    @FXML private TextField remiseField;
    @FXML private TextField paidField;
    @FXML private RadioButton rbEspeces;
    @FXML private RadioButton rbCarte;
    @FXML private Label totalLabel;

    private final OrderService orderService = new OrderService();
    private final InvoiceService invoiceService = new InvoiceService();
    private final PaymentService paymentService = new PaymentService();
    private final ObservableList<Order> pendingOrders = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        ToggleGroup group = new ToggleGroup();
        rbEspeces.setToggleGroup(group);
        rbCarte.setToggleGroup(group);
        rbEspeces.setSelected(true);

        cartList.setItems(pendingOrders);
        cartList.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> updateTotal());

        // Auto-update as you type or switch payment mode
        remiseField.textProperty().addListener((obs, o, n) -> updateTotal());
        paidField.textProperty().addListener((obs, o, n) -> updateTotal());
        rbEspeces.selectedProperty().addListener((obs, o, n) -> updateTotal());
        rbCarte.selectedProperty().addListener((obs, o, n) -> updateTotal());

        loadOrders();
    }

    private void loadOrders() {
        pendingOrders.clear();
        if (UserSession.isDemoMode()) {
            Order o = new Order();
            o.setId(1); o.setTableNumero(2); o.setTotal(155);
            o.setItems(List.of(
                    new OrderItem(1, "Pizza Margherita", 1, 80, ""),
                    new OrderItem(2, "Burger Gourmet", 1, 75, "")
            ));
            pendingOrders.add(o);
        } else {
            try {
                pendingOrders.addAll(orderService.findUnpaid());
            } catch (SQLException e) {
                UserSession.setDemoMode(true);
            }
        }
    }

    private void updateTotal() {
        Order selected = cartList.getSelectionModel().getSelectedItem();
        boolean isCard = rbCarte.isSelected();
        paidField.setDisable(isCard);

        if (selected == null) {
            totalLabel.setText("Total : 0 DH");
            if (isCard) {
                paidField.clear();
            }
            return;
        }

        double remise = parseDouble(remiseField.getText());
        double ttc = Math.max(0, selected.getTotal() - remise);

        if (isCard) {
            String ttcText = String.format(java.util.Locale.US, "%.2f", ttc);
            if (!ttcText.equals(paidField.getText())) {
                paidField.setText(ttcText);
            }
            totalLabel.setText("Total TTC : " + UiHelper.money(ttc));
        } else {
            double paid = parseDouble(paidField.getText());
            if (paid > ttc) {
                double change = Math.round((paid - ttc) * 100.0) / 100.0;
                totalLabel.setText("Total TTC : " + UiHelper.money(ttc) + "\nRendre : " + UiHelper.money(change));
            } else {
                totalLabel.setText("Total TTC : " + UiHelper.money(ttc));
            }
        }
    }

    @FXML
    private void onClear() {
        remiseField.clear();
        paidField.clear();
        cartList.getSelectionModel().clearSelection();
        totalLabel.setText("Total : 0 DH");
    }

    @FXML
    private void onPay() {
        Order selected = cartList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.info("Caisse", "Sélectionnez une commande à encaisser.");
            return;
        }
        double remise = parseDouble(remiseField.getText());
        double montantPaye = parseDouble(paidField.getText());
        PaymentMode mode = rbCarte.isSelected() ? PaymentMode.CARTE : PaymentMode.ESPECES;

        if (UserSession.isDemoMode()) {
            UiHelper.info("Mode démo", "Paiement simulé (" + mode + ") pour " + selected.getDisplayCode());
            onClear();
            return;
        }
        try {
            int caissierId = UserSession.getCurrentUser() != null ? UserSession.getCurrentUser().getId() : 1;
            Invoice invoice = invoiceService.createInvoice(selected, caissierId, remise);
            paymentService.processPayment(invoice, mode, montantPaye);
            Payment payment = paymentService.processPayment(invoice, mode, montantPaye);
            String pdfPath = "facture_" + invoice.getId() + ".pdf";
            PDFGenerator.generateInvoice(invoice, selected.getItems(), payment, pdfPath);
            invoiceService.attachPdfPath(invoice, pdfPath);
            orderService.updateStatus(selected, com.restaurant.model.enums.OrderStatus.SERVIE);
            pendingOrders.remove(selected);
            UiHelper.info("Paiement réussi", "Facture générée : " + pdfPath);
            loadOrders();
            onClear();
        } catch (Exception e) {
            UiHelper.error("Erreur paiement", e.getMessage());
        }
    }

    private double parseDouble(String s) {
        try {
            return (s == null || s.isBlank()) ? 0 : Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}