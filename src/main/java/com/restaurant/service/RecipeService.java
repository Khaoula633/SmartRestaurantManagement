package com.restaurant.service;

import com.restaurant.dao.RecipeDAO;
import com.restaurant.model.Recipe;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

/** Recettes : quantité de chaque ingrédient pour UNE portion d'un plat (F-24). */
public class RecipeService {

    private final RecipeDAO dao = new RecipeDAO();

    public List<Recipe> getRecipe(int dishId) throws ServiceException {
        try {
            return dao.findByDish(dishId);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement de la recette");
        }
    }

    /** Ajoute l'ingrédient à la recette, ou modifie sa quantité s'il y est déjà. */
    public void addOrUpdate(int dishId, int ingredientId, BigDecimal quantity) throws ServiceException {
        if (dishId <= 0) throw new ServiceException("Choisissez un plat.");
        if (ingredientId <= 0) throw new ServiceException("Choisissez un ingrédient.");
        if (quantity == null || quantity.signum() <= 0) {
            throw new ServiceException("La quantité doit être strictement positive.");
        }
        BigDecimal q = quantity.setScale(3, RoundingMode.HALF_UP);
        if (q.signum() == 0) throw new ServiceException("La quantité est trop petite (minimum 0,001).");
        try {
            dao.upsert(new Recipe(dishId, ingredientId, q));
        } catch (SQLException e) {
            throw ServiceException.from(e, "Enregistrement de la recette");
        }
    }

    public void remove(int dishId, int ingredientId) throws ServiceException {
        try {
            dao.delete(dishId, ingredientId);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Suppression de l'ingrédient de la recette");
        }
    }
}
