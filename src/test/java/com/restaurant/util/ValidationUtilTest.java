package com.restaurant.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ValidationUtilTest {

    @Test
    void isNotBlank() {
        assertTrue(ValidationUtil.isNotBlank("abc"));
        assertFalse(ValidationUtil.isNotBlank("   "));
        assertFalse(ValidationUtil.isNotBlank(null));
    }

    @Test
    void isEmail() {
        assertTrue(ValidationUtil.isEmail("khawla@email.com"));
        assertFalse(ValidationUtil.isEmail("pas-un-email"));
    }

    @Test
    void isPositive() {
        assertTrue(ValidationUtil.isPositive(10));
        assertFalse(ValidationUtil.isPositive(0));
    }
}
