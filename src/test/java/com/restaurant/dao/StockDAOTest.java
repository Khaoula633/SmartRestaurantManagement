package com.restaurant.dao;

import com.restaurant.TestDb;
import com.restaurant.database.DatabaseConnection;
import com.restaurant.model.Ingredient;
import com.restaurant.model.StockMovement;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StockDAOTest {

    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final StockMovementDAO movementDAO = new StockMovementDAO();

    @Test
    void movementIsStoredAndFilterable() throws Exception {
        TestDb.requireDb();
        Ingredient ing = new Ingredient();
        ing.setName(TestDb.unique("TEST_ing"));
        ing.setUnit("kg");
        ingredientDAO.insert(ing);
        try {
            StockMovement m = new StockMovement();
            m.setIngredientId(ing.getId());
            m.setType(StockMovement.Type.ENTREE);
            m.setQuantity(new BigDecimal("7.50"));
            m.setComment("test");
            try (Connection c = DatabaseConnection.getConnection()) {
                movementDAO.insert(c, m);
                ingredientDAO.addToStock(c, ing.getId(), m.getQuantity());
            }
            assertTrue(m.getId() > 0);
            assertEquals(0, new BigDecimal("7.50").compareTo(ingredientDAO.findById(ing.getId()).getStockQuantity()));

            List<StockMovement> all = movementDAO.find(ing.getId(), null, null, null);
            assertEquals(1, all.size());
            assertEquals(StockMovement.Type.ENTREE, all.get(0).getType());
            assertEquals(ing.getName(), all.get(0).getIngredientName());

            assertEquals(1, movementDAO.find(ing.getId(), StockMovement.Type.ENTREE, LocalDate.now(), LocalDate.now()).size());
            assertEquals(0, movementDAO.find(ing.getId(), StockMovement.Type.PERTE, null, null).size());
            assertEquals(0, movementDAO.find(ing.getId(), null, LocalDate.now().plusDays(1), null).size());
        } finally {
            TestDb.exec("DELETE FROM mouvements_stock WHERE ingredient_id = ?", ing.getId());
            ingredientDAO.delete(ing.getId());
        }
    }
}
