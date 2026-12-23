package com.restaurant.dao;

import com.restaurant.TestDb;
import com.restaurant.model.Category;
import com.restaurant.model.Dish;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DishDAOTest {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final DishDAO dishDAO = new DishDAO();

    @Test
    void crudSearchAndAvailability() throws Exception {
        TestDb.requireDb();
        Category cat = new Category(0, TestDb.unique("TEST_cat"), "test");
        categoryDAO.insert(cat);
        Dish d = new Dish();
        d.setCategoryId(cat.getId());
        d.setName(TestDb.unique("TEST_plat"));
        d.setDescription("desc");
        d.setPrice(new BigDecimal("55.50"));
        try {
            dishDAO.insert(d);
            assertTrue(d.getId() > 0);

            Dish found = dishDAO.findById(d.getId());
            assertEquals(cat.getName(), found.getCategoryName());
            assertEquals(0, new BigDecimal("55.50").compareTo(found.getPrice()));
            assertTrue(found.isAvailable());

            assertEquals(1, dishDAO.search(d.getName(), null, null).size());
            assertEquals(1, dishDAO.search(null, cat.getId(), true).size());
            assertEquals(0, dishDAO.search(null, cat.getId(), false).size());

            dishDAO.setAvailable(d.getId(), false);
            assertFalse(dishDAO.findById(d.getId()).isAvailable());
            assertEquals(1, dishDAO.search(null, cat.getId(), false).size());

            d.setName(d.getName() + "_bis");
            d.setPrice(new BigDecimal("60.00"));
            dishDAO.update(d);
            assertEquals(d.getName(), dishDAO.findById(d.getId()).getName());
        } finally {
            if (d.getId() > 0) dishDAO.delete(d.getId());
            categoryDAO.delete(cat.getId());
        }
    }

    @Test
    void categoryWithDishesCountsDishes() throws Exception {
        TestDb.requireDb();
        Category cat = new Category(0, TestDb.unique("TEST_cat"), null);
        categoryDAO.insert(cat);
        Dish d = new Dish();
        d.setCategoryId(cat.getId());
        d.setName(TestDb.unique("TEST_plat"));
        d.setPrice(BigDecimal.TEN);
        try {
            dishDAO.insert(d);
            assertEquals(1, categoryDAO.countDishes(cat.getId()));
        } finally {
            dishDAO.delete(d.getId());
            categoryDAO.delete(cat.getId());
        }
    }
}
