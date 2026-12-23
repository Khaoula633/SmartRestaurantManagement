package com.restaurant.service;

import com.restaurant.model.Dish;
import com.restaurant.model.Ingredient;
import com.restaurant.model.Supplier;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Règles de validation : elles échouent AVANT tout accès à la base, donc testables sans MySQL. */
class ServiceValidationTest {

    @Test
    void categoryNameIsRequired() {
        assertThrows(ServiceException.class, () -> new CategoryService().add("   ", null));
    }

    @Test
    void categoryNameTooLongIsRejected() {
        assertThrows(ServiceException.class, () -> new CategoryService().add("x".repeat(81), null));
    }

    @Test
    void dishNeedsNameCategoryAndNonNegativePrice() {
        DishService s = new DishService();
        Dish noName = new Dish(); noName.setCategoryId(1); noName.setPrice(BigDecimal.TEN);
        Dish noCat = new Dish(); noCat.setName("Pizza"); noCat.setPrice(BigDecimal.TEN);
        Dish negPrice = new Dish(); negPrice.setName("Pizza"); negPrice.setCategoryId(1); negPrice.setPrice(new BigDecimal("-1"));
        assertThrows(ServiceException.class, () -> s.add(noName));
        assertThrows(ServiceException.class, () -> s.add(noCat));
        assertThrows(ServiceException.class, () -> s.add(negPrice));
    }

    @Test
    void ingredientNeedsNameUnitAndPositiveThreshold() {
        IngredientService s = new IngredientService();
        Ingredient noUnit = new Ingredient(); noUnit.setName("Tomate"); noUnit.setAlertThreshold(BigDecimal.ONE);
        Ingredient negThr = new Ingredient(); negThr.setName("Tomate"); negThr.setUnit("kg"); negThr.setAlertThreshold(new BigDecimal("-1"));
        assertThrows(ServiceException.class, () -> s.update(noUnit));
        assertThrows(ServiceException.class, () -> s.update(negThr));
        assertThrows(ServiceException.class, () -> s.create(noUnit, BigDecimal.ZERO, null));
    }

    @Test
    void recipeQuantityMustBePositive() {
        RecipeService s = new RecipeService();
        assertThrows(ServiceException.class, () -> s.addOrUpdate(1, 1, BigDecimal.ZERO));
        assertThrows(ServiceException.class, () -> s.addOrUpdate(1, 1, new BigDecimal("-2")));
        assertThrows(ServiceException.class, () -> s.addOrUpdate(0, 1, BigDecimal.ONE));
    }

    @Test
    void supplierNameEmailAndPhoneAreChecked() {
        SupplierService s = new SupplierService();
        Supplier noName = new Supplier();
        Supplier badMail = new Supplier(); badMail.setName("F"); badMail.setEmail("pas-un-email");
        Supplier badPhone = new Supplier(); badPhone.setName("F"); badPhone.setPhone("abc");
        assertThrows(ServiceException.class, () -> s.add(noName));
        assertThrows(ServiceException.class, () -> s.add(badMail));
        assertThrows(ServiceException.class, () -> s.add(badPhone));
    }
}
