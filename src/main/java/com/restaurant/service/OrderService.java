package com.restaurant.service;

import com.restaurant.dao.OrderDAO;
import com.restaurant.dao.OrderItemDAO;
import com.restaurant.dao.TableDAO;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.TableStatus;

import java.sql.SQLException;
import java.util.List;

/** Logique métier des commandes. [ABDELHADI] */
public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO itemDAO = new OrderItemDAO();
    private final TableDAO tableDAO = new TableDAO();

    public List<Order> findAll() throws SQLException {
        return orderDAO.findAll();
    }

    public List<Order> findByStatus(OrderStatus status) throws SQLException {
        return orderDAO.findByStatus(status);
    }

    public Order createOrder(int tableId, int serveurId, List<OrderItem> items) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Une commande doit contenir au moins un plat.");
        }
        Order order = new Order();
        order.setTableId(tableId);
        order.setServeurId(serveurId);
        order.setStatut(OrderStatus.EN_ATTENTE);
        order.setItems(items);
        order.recalculateTotal();

        int id = orderDAO.insert(order);
        for (OrderItem item : items) {
            item.setCommandeId(id);
            itemDAO.insert(item);
        }
        tableDAO.updateStatus(tableId, TableStatus.OCCUPEE);
        return order;
    }

    public void updateStatus(Order order, OrderStatus newStatus) throws SQLException {
        orderDAO.updateStatus(order.getId(), newStatus);
        order.setStatut(newStatus);
        if (newStatus == OrderStatus.ANNULEE || newStatus == OrderStatus.SERVIE) {
            tableDAO.updateStatus(order.getTableId(), TableStatus.LIBRE);
        }
    }

    public void deleteOrder(Order order) throws SQLException {
        orderDAO.delete(order.getId());
    }
    public List<Order> findUnpaid() throws SQLException {
        return orderDAO.findUnpaid();
    }
}