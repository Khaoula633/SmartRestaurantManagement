package com.restaurant.service;

import com.restaurant.dao.StatisticsDAO;

import java.sql.SQLException;
import java.util.Map;

/** Statistiques pour le dashboard et les rapports. [KHAWLA] */
public class StatisticsService {

    private final StatisticsDAO dao = new StatisticsDAO();

    public double revenueToday() throws SQLException { return dao.revenueToday(); }
    public int ordersToday() throws SQLException { return dao.ordersToday(); }
    public int reservationsToday() throws SQLException { return dao.reservationsToday(); }
    public int freeTables() throws SQLException { return dao.freeTables(); }
    public int totalTables() throws SQLException { return dao.totalTables(); }
    public Map<Integer, Double> revenueByMonth(int year) throws SQLException { return dao.revenueByMonth(year); }
    public Map<Integer, Integer> ordersByMonth(int year) throws SQLException { return dao.ordersByMonth(year); }
    public Map<String, Integer> topDishes(int limit) throws SQLException { return dao.topDishes(limit); }
}
