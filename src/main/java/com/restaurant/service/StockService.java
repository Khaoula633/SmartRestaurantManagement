package com.restaurant.service;

import com.restaurant.dao.DishDAO;
import com.restaurant.dao.IngredientDAO;
import com.restaurant.dao.RecipeDAO;
import com.restaurant.dao.StockMovementDAO;
import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Ingredient;
import com.restaurant.model.Recipe;
import com.restaurant.model.StockMovement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Logique des stocks : entrées, pertes, décrémentation automatique selon les recettes
 * (F-71, F-72, RG-03, RG-04). Chaque opération est une TRANSACTION : tout passe ou rien.
 *
 * <p><b>API pour Abdelhadi (commandes)</b> :
 * <ul>
 *   <li>{@link #checkDishStock(int, int)} : vérifier avant d'ajouter un plat à une commande (F-36)</li>
 *   <li>{@link #consumeForOrder(Map, Integer, String)} : à l'envoi en cuisine (RG-04)</li>
 *   <li>{@link #restoreForOrder(Map, Integer, String)} : annulation avant préparation (RG-04)</li>
 * </ul>
 */
public class StockService {

    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final StockMovementDAO movementDAO = new StockMovementDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final DishDAO dishDAO = new DishDAO();

    @FunctionalInterface
    private interface TxBody {
        void run(Connection c) throws SQLException, ServiceException;
    }

    private void inTransaction(String context, TxBody body) throws ServiceException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                body.run(c);
                c.commit();
            } catch (SQLException | ServiceException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw ServiceException.from(e, context);
        }
    }

    // ------------------------------------------------------------------ entrées / pertes

    /** Enregistre un approvisionnement (F-72). supplierId et userId peuvent être null. */
    public void registerEntry(int ingredientId, Integer supplierId, BigDecimal quantity,
                              Integer userId, String comment) throws ServiceException {
        BigDecimal q = normalize(quantity);
        inTransaction("Enregistrement de l'entrée", c -> {
            applyMovement(c, ingredientId, supplierId, userId, StockMovement.Type.ENTREE, q, comment);
            dishDAO.disableUnpreparableDishes(c);
        });
    }

    /** Enregistre une perte (casse, péremption...) : le stock diminue (F-72). */
    public void registerLoss(int ingredientId, BigDecimal quantity,
                             Integer userId, String comment) throws ServiceException {
        BigDecimal q = normalize(quantity);
        inTransaction("Enregistrement de la perte", c -> {
            applyMovement(c, ingredientId, null, userId, StockMovement.Type.PERTE, q, comment);
            dishDAO.disableUnpreparableDishes(c);
        });
    }

    // ------------------------------------------------------------------ commandes (Abdelhadi)

    /**
     * Décrémente le stock pour les plats d'une commande (SORTIE), selon les recettes.
     * Tout ou rien : si UN ingrédient manque, rien n'est modifié et une ServiceException est levée.
     * @param dishQuantities plat (id) → nombre de portions
     * @param reference      texte libre enregistré dans l'historique, ex. "Commande #12"
     */
    public void consumeForOrder(Map<Integer, Integer> dishQuantities, Integer userId,
                                String reference) throws ServiceException {
        inTransaction("Décrémentation du stock", c -> {
            for (Map.Entry<Integer, BigDecimal> e : computeNeeds(c, dishQuantities).entrySet()) {
                BigDecimal q = e.getValue().setScale(2, RoundingMode.HALF_UP);
                if (q.signum() == 0) continue;
                applyMovement(c, e.getKey(), null, userId, StockMovement.Type.SORTIE, q, reference);
            }
            dishDAO.disableUnpreparableDishes(c); // RG-03
        });
    }

    /** Restitue le stock d'une commande annulée avant préparation (RG-04). */
    public void restoreForOrder(Map<Integer, Integer> dishQuantities, Integer userId,
                                String reference) throws ServiceException {
        inTransaction("Restitution du stock", c -> {
            for (Map.Entry<Integer, BigDecimal> e : computeNeeds(c, dishQuantities).entrySet()) {
                BigDecimal q = e.getValue().setScale(2, RoundingMode.HALF_UP);
                if (q.signum() == 0) continue;
                applyMovement(c, e.getKey(), null, userId, StockMovement.Type.ENTREE, q, reference);
            }
        });
    }

    /**
     * Liste (lisible) des ingrédients insuffisants pour préparer {@code portions} portions du plat.
     * Liste vide = le plat peut être préparé. Un plat sans recette est toujours préparable.
     */
    public List<String> checkDishStock(int dishId, int portions) throws ServiceException {
        if (portions <= 0) throw new ServiceException("Le nombre de portions doit être positif.");
        try (Connection c = DatabaseConnection.getConnection()) {
            List<String> missing = new ArrayList<>();
            for (Recipe r : recipeDAO.findByDish(c, dishId)) {
                Ingredient i = ingredientDAO.findById(c, r.getIngredientId());
                BigDecimal need = r.getQuantity().multiply(BigDecimal.valueOf(portions));
                if (i.getStockQuantity().compareTo(need) < 0) {
                    missing.add(i.getName() + " (besoin " + plain(need) + " " + i.getUnit()
                            + ", disponible " + plain(i.getStockQuantity()) + ")");
                }
            }
            return missing;
        } catch (SQLException e) {
            throw ServiceException.from(e, "Vérification du stock");
        }
    }

    public boolean canPrepare(int dishId, int portions) throws ServiceException {
        return checkDishStock(dishId, portions).isEmpty();
    }

    // ------------------------------------------------------------------ historique

    public List<StockMovement> getHistory(Integer ingredientId, StockMovement.Type type,
                                          LocalDate from, LocalDate to) throws ServiceException {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ServiceException("La date de début doit être avant la date de fin.");
        }
        try {
            return movementDAO.find(ingredientId, type, from, to);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement de l'historique");
        }
    }

    // ------------------------------------------------------------------ interne

    /** Verrouille l'ingrédient, vérifie le stock, met à jour la quantité et écrit le mouvement. */
    private void applyMovement(Connection c, int ingredientId, Integer supplierId, Integer userId,
                               StockMovement.Type type, BigDecimal quantity, String comment)
            throws SQLException, ServiceException {
        Ingredient ing = ingredientDAO.findByIdForUpdate(c, ingredientId);
        if (ing == null) throw new ServiceException("Ingrédient introuvable.");

        BigDecimal delta = type == StockMovement.Type.ENTREE ? quantity : quantity.negate();
        if (ing.getStockQuantity().add(delta).signum() < 0) {
            throw new ServiceException("Stock insuffisant pour « " + ing.getName() + " » : disponible "
                    + plain(ing.getStockQuantity()) + " " + ing.getUnit() + ", demandé " + plain(quantity) + ".");
        }
        ingredientDAO.addToStock(c, ingredientId, delta);

        StockMovement m = new StockMovement();
        m.setIngredientId(ingredientId);
        m.setSupplierId(supplierId);
        m.setUserId(userId);
        m.setType(type);
        m.setQuantity(quantity);
        m.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        movementDAO.insert(c, m);
    }

    /** Besoins totaux par ingrédient (triés par id pour éviter les deadlocks). */
    private Map<Integer, BigDecimal> computeNeeds(Connection c, Map<Integer, Integer> dishQuantities)
            throws SQLException, ServiceException {
        if (dishQuantities == null || dishQuantities.isEmpty()) {
            throw new ServiceException("Aucun plat à traiter.");
        }
        Map<Integer, BigDecimal> needs = new TreeMap<>();
        for (Map.Entry<Integer, Integer> d : dishQuantities.entrySet()) {
            int portions = d.getValue() == null ? 0 : d.getValue();
            if (portions <= 0) throw new ServiceException("Le nombre de portions doit être positif.");
            for (Recipe r : recipeDAO.findByDish(c, d.getKey())) {
                needs.merge(r.getIngredientId(),
                        r.getQuantity().multiply(BigDecimal.valueOf(portions)), BigDecimal::add);
            }
        }
        return needs;
    }

    private static BigDecimal normalize(BigDecimal q) throws ServiceException {
        if (q == null || q.signum() <= 0) throw new ServiceException("La quantité doit être strictement positive.");
        BigDecimal r = q.setScale(2, RoundingMode.HALF_UP);
        if (r.signum() == 0) throw new ServiceException("La quantité est trop petite (minimum 0,01).");
        return r;
    }

    private static String plain(BigDecimal v) {
        return v.stripTrailingZeros().toPlainString();
    }
}
