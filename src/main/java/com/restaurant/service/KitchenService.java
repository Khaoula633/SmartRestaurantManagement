package com.restaurant.service;

import com.restaurant.dao.OrderDAO;
import com.restaurant.model.Order;
import com.restaurant.model.enums.OrderStatus;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Logique métier de l'interface cuisine. [ABDELHADI] */
public class KitchenService {

    private final OrderDAO orderDAO = new OrderDAO();

    /** Commandes en attente ou en cours de préparation. */
    public List<Order> getActiveOrders() throws SQLException {
        List<Order> result = new ArrayList<>();
        result.addAll(orderDAO.findByStatus(OrderStatus.EN_ATTENTE));
        result.addAll(orderDAO.findByStatus(OrderStatus.EN_PREPARATION));
        return result;
    }

    public void startPreparation(Order order) throws SQLException {
        orderDAO.updateStatus(order.getId(), OrderStatus.EN_PREPARATION);
        order.setStatut(OrderStatus.EN_PREPARATION);
    }

    public void markReady(Order order) throws SQLException {
        orderDAO.updateStatus(order.getId(), OrderStatus.PRETE);
        order.setStatut(OrderStatus.PRETE);
    }
}