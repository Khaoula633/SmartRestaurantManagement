package com.restaurant.controller;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.service.OrderService;
import com.restaurant.session.AccessControl;
import com.restaurant.session.UserSession;
import com.restaurant.util.UiHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Gestion des commandes. [ABDELHADI] */
public class OrderController {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> colCode;
    @FXML private TableColumn<Order, String> colTable;
    @FXML private TableColumn<Order, String> colServeur;
    @FXML private TableColumn<Order, String> colDate;
    @FXML private TableColumn<Order, String> colTotal;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private Label countLabel;
    @FXML private HBox actionBar;

    private final OrderService orderService = new OrderService();
    private final ObservableList<Order> allOrders = FXCollections.observableArrayList();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @FXML
    private void initialize() {
        colCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDisplayCode()));
        colTable.setCellValueFactory(d -> new SimpleStringProperty("Table " + d.getValue().getTableNumero()));
        colServeur.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getServeurNom()));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateCreation() != null ? d.getValue().getDateCreation().format(fmt) : ""));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(UiHelper.money(d.getValue().getTotal())));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut().name()));

        boolean editable = AccessControl.canEdit("orders");
        actionBar.setVisible(editable);
        actionBar.setManaged(editable);

        loadOrders();
    }

    private void loadOrders() {
        allOrders.clear();
        if (UserSession.isDemoMode()) {
            allOrders.addAll(demoOrders());
        } else {
            try {
                allOrders.addAll(orderService.findAll());
            } catch (SQLException e) {
                UserSession.setDemoMode(true);
                allOrders.addAll(demoOrders());
            }
        }
        ordersTable.setItems(allOrders);
        countLabel.setText("Total : " + allOrders.size() + " commandes");
    }

    @FXML private void onFilterAll()      { filterBy(null); }
    @FXML private void onFilterPending()  { filterBy(OrderStatus.EN_ATTENTE); }
    @FXML private void onFilterKitchen()  { filterBy(OrderStatus.EN_PREPARATION); }
    @FXML private void onFilterReady()    { filterBy(OrderStatus.PRETE); }
    @FXML private void onFilterServed()   { filterBy(OrderStatus.SERVIE); }

    private void filterBy(OrderStatus status) {
        if (status == null) {
            ordersTable.setItems(allOrders);
        } else {
            ordersTable.setItems(allOrders.filtered(o -> o.getStatut() == status));
        }
        countLabel.setText("Total : " + ordersTable.getItems().size() + " commandes");
    }

    @FXML
    private void onMarkPreparing() { changeSelectedStatus(OrderStatus.EN_PREPARATION); }

    @FXML
    private void onMarkReady() { changeSelectedStatus(OrderStatus.PRETE); }

    @FXML
    private void onMarkServed() { changeSelectedStatus(OrderStatus.SERVIE); }

    @FXML
    private void onCancelOrder() { changeSelectedStatus(OrderStatus.ANNULEE); }

    private void changeSelectedStatus(OrderStatus newStatus) {
        if (!AccessControl.canEdit("orders")) return;
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.info("Commande", "Sélectionnez une commande.");
            return;
        }
        if (UserSession.isDemoMode()) {
            selected.setStatut(newStatus);
            ordersTable.refresh();
            return;
        }
        try {
            orderService.updateStatus(selected, newStatus);
            ordersTable.refresh();
        } catch (SQLException e) {
            UiHelper.error("Erreur SQL", e.getMessage());
        }
    }

    private List<Order> demoOrders() {
        Order o1 = new Order();
        o1.setId(1); o1.setTableNumero(2); o1.setServeurNom("Abdelhadi");
        o1.setStatut(OrderStatus.EN_ATTENTE); o1.setTotal(155);
        o1.setDateCreation(LocalDateTime.now().minusMinutes(15));
        o1.setItems(List.of(
                new OrderItem(1, "Pizza Margherita", 1, 80, ""),
                new OrderItem(2, "Burger Gourmet", 1, 75, "")
        ));

        Order o2 = new Order();
        o2.setId(2); o2.setTableNumero(3); o2.setServeurNom("Khawla");
        o2.setStatut(OrderStatus.EN_PREPARATION); o2.setTotal(90);
        o2.setDateCreation(LocalDateTime.now().minusMinutes(10));
        o2.setItems(List.of(new OrderItem(3, "Tagine Marocain", 1, 90, "")));

        Order o3 = new Order();
        o3.setId(3); o3.setTableNumero(1); o3.setServeurNom("Wissal");
        o3.setStatut(OrderStatus.PRETE); o3.setTotal(60);
        o3.setDateCreation(LocalDateTime.now().minusMinutes(5));
        o3.setItems(List.of(new OrderItem(4, "Salade César", 1, 60, "")));

        return List.of(o1, o2, o3);
    }
}