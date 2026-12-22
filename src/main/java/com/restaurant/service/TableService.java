package com.restaurant.service;

import com.restaurant.dao.TableDAO;
import com.restaurant.model.RestaurantTable;
import com.restaurant.model.enums.TableStatus;

import java.sql.SQLException;
import java.util.List;

/** Gestion des tables. [KHAWLA] */
public class TableService {

    private final TableDAO tableDAO = new TableDAO();

    public List<RestaurantTable> findAll() throws SQLException { return tableDAO.findAll(); }

    public void changeStatus(RestaurantTable table, TableStatus status) throws SQLException {
        tableDAO.updateStatus(table.getId(), status);
        table.setStatut(status);
    }
}
