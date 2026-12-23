package com.restaurant.service;

import com.restaurant.TestDb;
import com.restaurant.dao.*;
import com.restaurant.model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StockServiceTest {

    private final StockService stock = new StockService();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final DishDAO dishDAO = new DishDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();

    private Category cat;
    private Dish dish;
    private Ingredient ing;

    // ---------------------------------------------------------------- validations (sans base de données)

    @Test
    void entryWithZeroQuantityIsRejected() {
        assertThrows(ServiceException.class, () -> stock.registerEntry(1, null, BigDecimal.ZERO, null, null));
    }

    @Test
    void lossWithNegativeQuantityIsRejected() {
        assertThrows(ServiceException.class, () -> stock.registerLoss(1, new BigDecimal("-3"), null, null));
    }

    @Test
    void quantityRoundingToZeroIsRejected() {
        assertThrows(ServiceException.class, () -> stock.registerEntry(1, null, new BigDecimal("0.001"), null, null));
    }

    @Test
    void consumeWithoutDishesIsRejected() {
        assertThrows(ServiceException.class, () -> stock.consumeForOrder(Map.of(), null, "test"));
    }

    @Test
    void historyWithInvertedDatesIsRejected() {
        assertThrows(ServiceException.class, () -> stock.getHistory(null, null,
                java.time.LocalDate.now(), java.time.LocalDate.now().minusDays(2)));
    }

    // ---------------------------------------------------------------- intégration (MySQL)

    @BeforeEach
    void setUp() throws Exception {
        if (!TestDb.available()) return;
        cat = new Category(0, TestDb.unique("TEST_cat"), null);
        categoryDAO.insert(cat);
        dish = new Dish();
        dish.setCategoryId(cat.getId());
        dish.setName(TestDb.unique("TEST_plat"));
        dish.setPrice(new BigDecimal("50"));
        dishDAO.insert(dish);
        ing = new Ingredient();
        ing.setName(TestDb.unique("TEST_ing"));
        ing.setUnit("kg");
        ing.setAlertThreshold(new BigDecimal("2"));
        ingredientDAO.insert(ing);
        recipeDAO.upsert(new Recipe(dish.getId(), ing.getId(), new BigDecimal("3.000"))); // 3 kg par portion
    }

    @AfterEach
    void tearDown() throws Exception {
        if (cat == null) return;
        TestDb.exec("DELETE FROM mouvements_stock WHERE ingredient_id = ?", ing.getId());
        TestDb.exec("DELETE FROM recettes WHERE plat_id = ?", dish.getId());
        dishDAO.delete(dish.getId());
        ingredientDAO.delete(ing.getId());
        categoryDAO.delete(cat.getId());
    }

    private BigDecimal currentStock() throws Exception {
        return ingredientDAO.findById(ing.getId()).getStockQuantity();
    }

    @Test
    void entryThenLossUpdatesStockAndHistory() throws Exception {
        TestDb.requireDb();
        stock.registerEntry(ing.getId(), null, new BigDecimal("10"), null, "livraison");
        stock.registerLoss(ing.getId(), new BigDecimal("2.5"), null, "casse");
        assertEquals(0, new BigDecimal("7.50").compareTo(currentStock()));

        List<StockMovement> history = stock.getHistory(ing.getId(), null, null, null);
        assertEquals(2, history.size());
    }

    @Test
    void lossGreaterThanStockIsRefusedAndNothingChanges() throws Exception {
        TestDb.requireDb();
        stock.registerEntry(ing.getId(), null, new BigDecimal("4"), null, null);
        assertThrows(ServiceException.class, () -> stock.registerLoss(ing.getId(), new BigDecimal("5"), null, null));
        assertEquals(0, new BigDecimal("4.00").compareTo(currentStock()));
        assertEquals(1, stock.getHistory(ing.getId(), null, null, null).size());
    }

    @Test
    void orderConsumptionDecrementsStockAndDisablesDishWhenStockRunsOut() throws Exception {
        TestDb.requireDb();
        stock.registerEntry(ing.getId(), null, new BigDecimal("10"), null, null);
        assertTrue(stock.canPrepare(dish.getId(), 3)); // 9 kg <= 10 kg
        assertFalse(stock.canPrepare(dish.getId(), 4)); // 12 kg > 10 kg

        stock.consumeForOrder(Map.of(dish.getId(), 2), null, "Commande test");   // -6 kg -> 4 kg
        assertEquals(0, new BigDecimal("4.00").compareTo(currentStock()));
        assertTrue(dishDAO.findById(dish.getId()).isAvailable());

        stock.consumeForOrder(Map.of(dish.getId(), 1), null, "Commande test");   // -3 kg -> 1 kg < 3 kg
        assertEquals(0, new BigDecimal("1.00").compareTo(currentStock()));
        assertFalse(dishDAO.findById(dish.getId()).isAvailable(), "RG-03 : plat désactivé automatiquement");
    }

    @Test
    void orderConsumptionIsAllOrNothing() throws Exception {
        TestDb.requireDb();
        stock.registerEntry(ing.getId(), null, new BigDecimal("5"), null, null);
        // 2 portions = 6 kg > 5 kg : refusé, le stock ne bouge pas
        assertThrows(ServiceException.class, () -> stock.consumeForOrder(Map.of(dish.getId(), 2), null, "x"));
        assertEquals(0, new BigDecimal("5.00").compareTo(currentStock()));
    }

    @Test
    void cancelledOrderRestoresStock() throws Exception {
        TestDb.requireDb();
        stock.registerEntry(ing.getId(), null, new BigDecimal("10"), null, null);
        stock.consumeForOrder(Map.of(dish.getId(), 2), null, "Commande test");
        stock.restoreForOrder(Map.of(dish.getId(), 2), null, "Annulation test");
        assertEquals(0, new BigDecimal("10.00").compareTo(currentStock()));
    }
}
