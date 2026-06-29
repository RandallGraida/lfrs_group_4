package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryDaoTest {

    private final CategoryDao categoryDao = new CategoryDao();

    @BeforeAll
    public static void initDb() {
        DatabaseManager.initializeDatabase();
    }

    @BeforeEach
    public void cleanUp() throws Exception {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
            stmt.execute("DELETE FROM categories");
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    @Test
    public void testFindById_NonExistent_ReturnsNull() {
        assertNull(categoryDao.findById(9999));
    }

    @Test
    public void testFindByCategoryName_NonExistent_ReturnsNull() {
        assertNull(categoryDao.findByCategoryName("NonExistentCategory"));
    }

    @Test
    public void testSaveAndFindById() {
        Category category = new Category(null, "Electronics");
        categoryDao.save(category);
        assertNotNull(category.getId());

        Category found = categoryDao.findById(category.getId());
        assertNotNull(found);
        assertEquals("Electronics", found.getCategoryName());
    }

    @Test
    public void testFindByCategoryName() {
        categoryDao.save(new Category(null, "Books"));
        Category found = categoryDao.findByCategoryName("Books");
        assertNotNull(found);
        assertEquals("Books", found.getCategoryName());
    }

    @Test
    public void testFindAll() {
        categoryDao.save(new Category(null, "Cat 1"));
        categoryDao.save(new Category(null, "Cat 2"));
        List<Category> all = categoryDao.findAll();
        assertEquals(2, all.size());
    }
}
