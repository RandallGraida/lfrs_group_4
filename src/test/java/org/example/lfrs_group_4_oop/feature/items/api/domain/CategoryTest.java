package org.example.lfrs_group_4_oop.feature.items.api.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryTest {

    @Test
    public void testParameterizedConstructorAndGetters() {
        Category category = new Category(1, "Electronics");
        assertEquals(1, category.getId());
        assertEquals("Electronics", category.getCategoryName());
    }

    @Test
    public void testDefaultConstructorAndSetters() {
        Category category = new Category();
        category.setId(5);
        category.setCategoryName("Documents");
        assertEquals(5, category.getId());
        assertEquals("Documents", category.getCategoryName());
    }

    @Test
    public void testToString() {
        Category category = new Category(1, "Wallets");
        String expected = "Category{id=1, categoryName='Wallets'}";
        assertEquals(expected, category.toString());
    }
}
