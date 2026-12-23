package com.restaurant.service;

import com.restaurant.dao.DishDAO;
import com.restaurant.model.Dish;

import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

public class DishService {

    private final DishDAO dao = new DishDAO();
    private final StockService stockService = new StockService();

    public List<Dish> getAll() throws ServiceException {
        return search(null, null, null);
    }

    /** Recherche et filtrage (F-25). */
    public List<Dish> search(String text, Integer categoryId, Boolean available) throws ServiceException {
        try {
            return dao.search(text, categoryId, available);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement des plats");
        }
    }

    public Dish add(Dish d) throws ServiceException {
        validate(d);
        try {
            dao.insert(d);
            return d;
        } catch (SQLException e) {
            throw ServiceException.from(e, "Ajout du plat");
        }
    }

    public void update(Dish d) throws ServiceException {
        validate(d);
        if (d.isAvailable()) ensureStockForActivation(d.getId());
        try {
            dao.update(d);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Modification du plat");
        }
    }

    /** Active / désactive un plat (F-22). On ne peut pas activer un plat dont le stock est insuffisant (RG-03). */
    public void setAvailable(int dishId, boolean available) throws ServiceException {
        if (available) ensureStockForActivation(dishId);
        try {
            dao.setAvailable(dishId, available);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Changement de disponibilité");
        }
    }

    public void delete(int id) throws ServiceException {
        try {
            dao.delete(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new ServiceException("Ce plat figure dans des commandes : il ne peut pas être supprimé. "
                        + "Désactivez-le pour le retirer du menu.", e);
            }
            throw ServiceException.from(e, "Suppression du plat");
        }
    }

    private void ensureStockForActivation(int dishId) throws ServiceException {
        if (dishId <= 0) return; // nouveau plat : pas encore de recette
        List<String> missing = stockService.checkDishStock(dishId, 1);
        if (!missing.isEmpty()) {
            throw new ServiceException("Impossible d'activer ce plat, stock insuffisant : "
                    + String.join(", ", missing) + ".");
        }
    }

    private void validate(Dish d) throws ServiceException {
        if (d.getName() == null || d.getName().isBlank()) throw new ServiceException("Le nom du plat est obligatoire.");
        d.setName(d.getName().trim());
        if (d.getName().length() > 100) throw new ServiceException("Le nom du plat est trop long (100 caractères maximum).");
        if (d.getCategoryId() <= 0) throw new ServiceException("Choisissez une catégorie.");
        if (d.getPrice() == null || d.getPrice().signum() < 0) {
            throw new ServiceException("Le prix doit être un nombre positif ou nul.");
        }
        d.setPrice(d.getPrice().setScale(2, RoundingMode.HALF_UP));
        if (d.getPrice().precision() > 10) throw new ServiceException("Le prix est trop grand.");
        String desc = d.getDescription() == null || d.getDescription().isBlank() ? null : d.getDescription().trim();
        if (desc != null && desc.length() > 255) throw new ServiceException("La description est trop longue (255 caractères maximum).");
        d.setDescription(desc);
    }
}
