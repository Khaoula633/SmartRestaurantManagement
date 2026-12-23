package com.restaurant.service;

import com.restaurant.dao.IngredientDAO;
import com.restaurant.dao.StockMovementDAO;
import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Ingredient;
import com.restaurant.model.StockMovement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class IngredientService {

    private final IngredientDAO dao = new IngredientDAO();
    private final StockMovementDAO movementDAO = new StockMovementDAO();

    public List<Ingredient> getAll() throws ServiceException {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement des ingrédients");
        }
    }

    /**
     * Crée un ingrédient. Si initialQuantity > 0, un mouvement ENTREE « Stock initial » est
     * enregistré dans la même transaction (le stock reste ainsi toujours traçable).
     */
    public Ingredient create(Ingredient ing, BigDecimal initialQuantity, Integer userId) throws ServiceException {
        validate(ing);
        BigDecimal initial = initialQuantity == null ? BigDecimal.ZERO : initialQuantity.setScale(2, RoundingMode.HALF_UP);
        if (initial.signum() < 0) throw new ServiceException("Le stock initial ne peut pas être négatif.");

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                dao.insert(c, ing);
                if (initial.signum() > 0) {
                    dao.addToStock(c, ing.getId(), initial);
                    StockMovement m = new StockMovement();
                    m.setIngredientId(ing.getId());
                    m.setUserId(userId);
                    m.setType(StockMovement.Type.ENTREE);
                    m.setQuantity(initial);
                    m.setComment("Stock initial");
                    movementDAO.insert(c, m);
                    ing.setStockQuantity(initial);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
            return ing;
        } catch (SQLException e) {
            throw ServiceException.from(e, "Ajout de l'ingrédient");
        }
    }

    /** Modifie nom, unité et seuil d'alerte. La quantité ne change que par les mouvements de stock. */
    public void update(Ingredient ing) throws ServiceException {
        validate(ing);
        try {
            dao.update(ing);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Modification de l'ingrédient");
        }
    }

    public void delete(int id) throws ServiceException {
        try {
            dao.delete(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new ServiceException("Cet ingrédient est utilisé dans une recette ou possède un historique "
                        + "de mouvements : suppression impossible.", e);
            }
            throw ServiceException.from(e, "Suppression de l'ingrédient");
        }
    }

    private void validate(Ingredient i) throws ServiceException {
        if (i.getName() == null || i.getName().isBlank()) throw new ServiceException("Le nom de l'ingrédient est obligatoire.");
        i.setName(i.getName().trim());
        if (i.getName().length() > 100) throw new ServiceException("Le nom est trop long (100 caractères maximum).");
        if (i.getUnit() == null || i.getUnit().isBlank()) throw new ServiceException("L'unité est obligatoire (kg, g, L, pièce...).");
        i.setUnit(i.getUnit().trim());
        if (i.getUnit().length() > 20) throw new ServiceException("L'unité est trop longue (20 caractères maximum).");
        if (i.getAlertThreshold() == null || i.getAlertThreshold().signum() < 0) {
            throw new ServiceException("Le seuil d'alerte doit être un nombre positif ou nul.");
        }
        i.setAlertThreshold(i.getAlertThreshold().setScale(2, RoundingMode.HALF_UP));
    }
}
