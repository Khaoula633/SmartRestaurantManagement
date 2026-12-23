package com.restaurant.dao;

import com.restaurant.TestDb;
import com.restaurant.model.Ingredient;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class IngredientDAOTest {

    private final IngredientDAO dao = new IngredientDAO();

    private Ingredient newIngredient(String threshold) {
        Ingredient i = new Ingredient();
        i.setName(TestDb.unique("TEST_ing"));
        i.setUnit("kg");
        i.setAlertThreshold(new BigDecimal(threshold));
        return i;
    }

    @Test
    void insertFindUpdateDelete() throws Exception {
        TestDb.requireDb();
        Ingredient i = newIngredient("2.00");
        dao.insert(i);
        try {
            assertTrue(i.getId() > 0);
            Ingredient found = dao.findById(i.getId());
            assertEquals(i.getName(), found.getName());
            assertEquals(0, found.getStockQuantity().compareTo(BigDecimal.ZERO));

            i.setUnit("g");
            dao.update(i);
            assertEquals("g", dao.findById(i.getId()).getUnit());
        } finally {
            dao.delete(i.getId());
        }
        assertNull(dao.findById(i.getId()));
    }

    @Test
    void ingredientUnderThresholdAppearsInLowStockView() throws Exception {
        TestDb.requireDb();
        Ingredient i = newIngredient("5.00"); // stock 0 <= seuil 5
        dao.insert(i);
        try {
            assertTrue(dao.findLowStock().stream().anyMatch(x -> x.getId() == i.getId()));
            assertTrue(dao.findById(i.getId()).isLowStock());
        } finally {
            dao.delete(i.getId());
        }
    }
}
