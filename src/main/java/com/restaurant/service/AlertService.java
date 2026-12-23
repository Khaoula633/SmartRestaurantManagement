package com.restaurant.service;

import com.restaurant.dao.IngredientDAO;
import com.restaurant.model.Ingredient;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Alertes de stock faible (F-73) : s'appuie sur la vue SQL v_stock_faible. */
public class AlertService {

    private final IngredientDAO dao = new IngredientDAO();

    public List<Ingredient> getLowStock() throws ServiceException {
        try {
            return dao.findLowStock();
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement des alertes de stock");
        }
    }

    public int countAlerts() throws ServiceException {
        return getLowStock().size();
    }

    /** Messages prêts à afficher (bannière du dashboard, notification...). */
    public List<String> getMessages() throws ServiceException {
        List<String> messages = new ArrayList<>();
        for (Ingredient i : getLowStock()) {
            String stock = i.getStockQuantity().stripTrailingZeros().toPlainString();
            String seuil = i.getAlertThreshold().stripTrailingZeros().toPlainString();
            if (i.getStockQuantity().signum() == 0) {
                messages.add("RUPTURE : " + i.getName() + " (seuil " + seuil + " " + i.getUnit() + ")");
            } else {
                messages.add("Stock faible : " + i.getName() + " — " + stock + " " + i.getUnit() + " (seuil " + seuil + ")");
            }
        }
        return messages;
    }
}
