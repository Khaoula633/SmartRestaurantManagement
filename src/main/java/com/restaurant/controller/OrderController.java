package com.restaurant.controller;

import com.restaurant.model.Dish;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.service.DishService;
import com.restaurant.service.OrderService;
import com.restaurant.service.ServiceException;
import com.restaurant.service.TableService;
import com.restaurant.session.AccessControl;
import com.restaurant.session.UserSession;
import com.restaurant.util.UiHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
    private final TableService tableService = new TableService();
    private final DishService dishService = new DishService();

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

    // ------------------------------------------------------------------ NOUVELLE COMMANDE

    @FXML
    private void onNewOrder() {
        if (!AccessControl.canEdit("orders")) return;

        List<Dish> dishes;
        List<RestaurantTable> tables;
        try {
            dishes = dishService.search(null, null, Boolean.TRUE);
            tables = tableService.findAll(); // <-- adapte si ton TableService utilise getAll()
        } catch (ServiceException | SQLException e) {
            UiHelper.error("Erreur de chargement", e.getMessage());
            return;
        }

        if (tables.isEmpty() || dishes.isEmpty()) {
            UiHelper.info("Commande", "Assurez-vous d'avoir au moins une table et un plat disponible.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle commande");
        ButtonType okType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        // Sélecteur de table
        ComboBox<RestaurantTable> tableBox = new ComboBox<>(FXCollections.observableArrayList(tables));
        tableBox.getSelectionModel().selectFirst();

        // Sélecteur de plat + quantité
        ComboBox<Dish> dishBox = new ComboBox<>(FXCollections.observableArrayList(dishes));
        dishBox.getSelectionModel().selectFirst();
        Spinner<Integer> qtySpinner = new Spinner<>(1, 50, 1);
        qtySpinner.setPrefWidth(75);
        Button addItemBtn = new Button("+ Ajouter");

        // Liste temporaire des plats ajoutés à la commande
        ObservableList<OrderItem> cart = FXCollections.observableArrayList();
        ListView<OrderItem> cartList = new ListView<>(cart);
        cartList.setPrefHeight(160);
        cartList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(OrderItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getQuantite() + "x " + item.getPlatNom() + " — " + UiHelper.money(item.getQuantite() * item.getPrixUnitaire()));
                }
            }
        });

        Label totalLabel = new Label("Total : 0 DH");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        addItemBtn.setOnAction(e -> {
            Dish d = dishBox.getValue();
            if (d == null) return;
            int qty = qtySpinner.getValue();
            double price = d.getPrice().doubleValue();
            cart.add(new OrderItem(d.getId(), d.getName(), qty, price, ""));
            double sum = cart.stream().mapToDouble(i -> i.getQuantite() * i.getPrixUnitaire()).sum();
            totalLabel.setText("Total : " + UiHelper.money(sum));
        });

        Button removeBtn = new Button("Retirer la ligne");
        removeBtn.setOnAction(e -> {
            OrderItem sel = cartList.getSelectionModel().getSelectedItem();
            if (sel != null) {
                cart.remove(sel);
                double sum = cart.stream().mapToDouble(i -> i.getQuantite() * i.getPrixUnitaire()).sum();
                totalLabel.setText("Total : " + UiHelper.money(sum));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        grid.addRow(0, new Label("Table *"), tableBox);

        HBox addRow = new HBox(8, dishBox, qtySpinner, addItemBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);
        grid.addRow(1, new Label("Plat *"), addRow);

        VBox cartBox = new VBox(6, cartList, new HBox(10, removeBtn, totalLabel));
        dialog.getDialogPane().setContent(new VBox(10, grid, new Label("Plats de la commande :"), cartBox));

        // Remplace uniquement le bloc "ok.addEventFilter(...)" dans onNewOrder() par ceci :
        Button ok = (Button) dialog.getDialogPane().lookupButton(okType);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            if (cart.isEmpty()) {
                UiHelper.info("Commande", "Ajoutez au moins un plat à la commande.");
                ev.consume();
                return;
            }
            RestaurantTable t = tableBox.getValue();
            int tableId = t.getId();
            int serveurId = UserSession.getCurrentUser() != null
                    ? UserSession.getCurrentUser().getId() : 1;

            if (UserSession.isDemoMode()) {
                Order order = new Order();
                order.setId(allOrders.size() + 1);
                order.setTableId(tableId);
                order.setTableNumero(t.getNumero());
                order.setServeurId(serveurId);
                order.setServeurNom(UserSession.getCurrentUser() != null
                        ? UserSession.getCurrentUser().getPrenom() + " " + UserSession.getCurrentUser().getNom()
                        : "Admin");
                order.setStatut(OrderStatus.EN_ATTENTE);
                order.setDateCreation(LocalDateTime.now());
                order.setItems(new ArrayList<>(cart));
                order.recalculateTotal();
                allOrders.add(0, order);
                countLabel.setText("Total : " + allOrders.size() + " commandes");
            } else {
                try {
                    orderService.createOrder(tableId, serveurId, new ArrayList<>(cart));
                    loadOrders();
                } catch (SQLException | IllegalArgumentException ex) {
                    UiHelper.error("Erreur", ex.getMessage());
                    ev.consume();
                }
            }
        });

        dialog.showAndWait();
    }

    // ------------------------------------------------------------------ FILTRES & STATUTS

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