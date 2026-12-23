package com.restaurant.controller;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.service.KitchenService;
import com.restaurant.session.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/** Interface Cuisine (tickets de préparation). [ABDELHADI] */
public class KitchenController {

    @FXML private FlowPane ticketsPane;

    private final KitchenService kitchenService = new KitchenService();

    @FXML
    private void initialize() {
        refreshTickets();
    }

    @FXML
    private void refreshTickets() {
        ticketsPane.getChildren().clear();
        List<Order> active;
        if (UserSession.isDemoMode()) {
            active = demoTickets();
        } else {
            try {
                active = kitchenService.getActiveOrders();
            } catch (SQLException e) {
                UserSession.setDemoMode(true);
                active = demoTickets();
            }
        }
        for (Order o : active) {
            ticketsPane.getChildren().add(buildCard(o));
        }
    }

    private VBox buildCard(Order order) {
        Label code = new Label(order.getDisplayCode() + " • Table " + order.getTableNumero());
        code.getStyleClass().add("section-title");

        Label status = new Label(order.getStatut() == OrderStatus.EN_ATTENTE ? "En attente" : "En cuisine");
        status.getStyleClass().addAll("badge",
                order.getStatut() == OrderStatus.EN_ATTENTE ? "badge-reservee" : "badge-occupee");

        VBox itemsBox = new VBox(4);
        for (OrderItem item : order.getItems()) {
            itemsBox.getChildren().add(new Label(item.getQuantite() + "x " + item.getPlatNom()));
        }

        Button actionBtn = new Button(order.getStatut() == OrderStatus.EN_ATTENTE
                ? "Démarrer préparation" : "Marquer comme prête");
        actionBtn.getStyleClass().add("btn-primary");
        actionBtn.setMaxWidth(Double.MAX_VALUE);
        actionBtn.setOnAction(e -> {
            if (!UserSession.isDemoMode()) {
                try {
                    if (order.getStatut() == OrderStatus.EN_ATTENTE) {
                        kitchenService.startPreparation(order);
                    } else {
                        kitchenService.markReady(order);
                    }
                } catch (SQLException ex) {
                    return;
                }
            }
            refreshTickets();
        });

        VBox card = new VBox(10, code, status, itemsBox, actionBtn);
        card.getStyleClass().add("card");
        card.setPrefWidth(250);
        card.setStyle("-fx-padding: 16;");
        return card;
    }

    private List<Order> demoTickets() {
        Order o1 = new Order();
        o1.setId(1); o1.setTableNumero(2); o1.setStatut(OrderStatus.EN_ATTENTE);
        o1.setItems(List.of(new OrderItem(1, "Pizza Margherita", 1, 80, "")));

        Order o2 = new Order();
        o2.setId(2); o2.setTableNumero(3); o2.setStatut(OrderStatus.EN_PREPARATION);
        o2.setItems(List.of(new OrderItem(2, "Tagine Marocain", 1, 90, "")));

        Order o3 = new Order();
        o3.setId(3); o3.setTableNumero(4); o3.setStatut(OrderStatus.EN_PREPARATION);
        o3.setItems(List.of(new OrderItem(3, "Burger Gourmet", 2, 75, "")));

        return List.of(o1, o2, o3);
    }
}